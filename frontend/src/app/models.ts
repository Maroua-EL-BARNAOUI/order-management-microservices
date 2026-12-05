export interface CustomerInput { name: string; address: string; email: string; phone: string; }
export interface Customer extends CustomerInput { id: string; }
export interface CategoryInput { name: string; description: string; }
export interface Category extends CategoryInput { id: string; }
export interface ProductInput { name: string; categoryId: string; price: number; }
export interface Product extends ProductInput { id: string; stockQuantity: number; status: ProductStatus; }

export const PRODUCT_STATES = {
  AVAILABLE: 'Disponible', OUT_OF_STOCK: 'Rupture', IN_PRODUCTION: 'En production', DISCONTINUED: 'Abandonné',
} as const;
export type ProductStatus = keyof typeof PRODUCT_STATES;

export const ORDER_STATES = {
  CREATED: 'Créée', ACTIVATED: 'Activée', ABANDONED: 'Abandonnée', IN_PREPARATION: 'En préparation',
  SHIPPED: 'Expédiée', DELIVERED: 'Livrée',
} as const;
export type OrderStatus = keyof typeof ORDER_STATES;
export const TRANSITIONS: Record<OrderStatus, readonly OrderStatus[]> = {
  CREATED: ['ACTIVATED', 'ABANDONED'], ACTIVATED: ['IN_PREPARATION', 'ABANDONED'],
  IN_PREPARATION: ['SHIPPED', 'ABANDONED'], SHIPPED: ['DELIVERED'], ABANDONED: [], DELIVERED: [],
};

export interface OrderLineInput { productId: string; quantity: number; discountPercent: number; }
export interface OrderLine extends OrderLineInput { id: string; unitPrice: number; }
export interface OrderInput { customerId: string; deliveryAddress: string; lines: OrderLineInput[]; }
export interface Order {
  id: string; customerId: string; orderDate: string; deliveryDate: string | null; deliveryAddress: string;
  status: OrderStatus; lines: OrderLine[]; total: number;
}
export interface OrderWindow { windowStart: string; windowEnd: string; count: number; total: number; }
