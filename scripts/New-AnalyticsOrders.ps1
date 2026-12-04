param(
    [Parameter(Mandatory)] [Guid] $CustomerId,
    [Parameter(Mandatory)] [Guid] $ProductId,
    [ValidateRange(1, 200)] [int] $Count = 12,
    [ValidateRange(0, 60000)] [int] $DelayMilliseconds = 1200,
    [ValidateRange(1, 100)] [int] $Quantity = 1,
    [ValidateRange(0, 100)] [decimal] $DiscountPercent = 0,
    [string] $BaseUrl = 'http://localhost:8080',
    [string] $BearerToken = $env:ORDER_API_TOKEN
)

$ErrorActionPreference = 'Stop'
$headers = @{}
if ($BearerToken) {
    $headers.Authorization = "Bearer $BearerToken"
}
$body = @{
    customerId = $CustomerId.ToString()
    deliveryAddress = 'Adresse fictive pour la démonstration Analytics'
    lines = @(@{ productId = $ProductId.ToString(); quantity = $Quantity; discountPercent = $DiscountPercent })
} | ConvertTo-Json -Depth 4 -Compress
$endpoint = $BaseUrl.TrimEnd('/') + '/api/command/orders'

for ($index = 1; $index -le $Count; $index++) {
    $response = Invoke-WebRequest -UseBasicParsing -Uri $endpoint -Method Post -Headers $headers `
        -ContentType 'application/json; charset=utf-8' -Body $body -TimeoutSec 15
    if ($response.StatusCode -ne 201) {
        throw "Expected HTTP 201, received $($response.StatusCode)."
    }
    $order = $response.Content | ConvertFrom-Json
    [PSCustomObject]@{ orderId = $order.id; status = [int]$response.StatusCode }
    if ($index -lt $Count -and $DelayMilliseconds -gt 0) {
        Start-Sleep -Milliseconds $DelayMilliseconds
    }
}
