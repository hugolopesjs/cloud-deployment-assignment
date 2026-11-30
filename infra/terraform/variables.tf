variable "subscription_id" {
  type        = string
  description = "Azure subscription ID (az account show --query id -o tsv)"
}

variable "location" {
  type        = string
  default     = "westeurope"
  description = "Azure region (student subscriptions only allow some: change it if you get a policy error)"
}

variable "api_image" {
  type        = string
  description = "Public image on Docker Hub, e.g. youruser/notes-api:1.0 (push it before terraform apply)"
}

variable "app_version" {
  type    = string
  default = "1.0"
}

variable "db_password" {
  type        = string
  sensitive   = true
  description = "Set it with: export TF_VAR_db_password='...' (never put it in a file)"
}
