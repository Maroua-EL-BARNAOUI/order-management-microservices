#!/usr/bin/env bash
# The official image runs this script once, while its temporary socket is open.

sql_password() {
    local value="$1"
    printf "'%s'" "${value//\'/\'\'}"
}

MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket --user=root --database=mysql <<SQL
SET SESSION sql_mode = 'NO_BACKSLASH_ESCAPES';

CREATE DATABASE IF NOT EXISTS customer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS inventory_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'customer_app'@'%' IDENTIFIED BY $(sql_password "$MYSQL_CUSTOMER_PASSWORD");
CREATE USER IF NOT EXISTS 'inventory_app'@'%' IDENTIFIED BY $(sql_password "$MYSQL_INVENTORY_PASSWORD");
CREATE USER IF NOT EXISTS 'order_app'@'%' IDENTIFIED BY $(sql_password "$MYSQL_ORDER_PASSWORD");

GRANT ALL ON \`customer\_db\`.* TO 'customer_app'@'%';
GRANT ALL ON \`inventory\_db\`.* TO 'inventory_app'@'%';
GRANT ALL ON \`order\_db\`.* TO 'order_app'@'%';
SQL
