output "web_url" {
  value = azurerm_storage_account.web.primary_web_endpoint
}

output "api_url" {
  value = "https://${azurerm_container_app.api.ingress[0].fqdn}"
}
