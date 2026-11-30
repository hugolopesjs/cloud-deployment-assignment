# Cloud seminar: Notes app

React-free, 3-service app: **static frontend** (Azure Blob Storage) -> **API** (Spring Boot, Azure Container Apps) -> **PostgreSQL** (Azure Database for PostgreSQL).

API: `GET /api/message`, `GET|POST /api/notes`, `GET|PUT|DELETE /api/notes/{id}`, probes at `/actuator/health/liveness` and `/actuator/health/readiness`.

Env vars: `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (required), `DB_PORT`, `DB_SSLMODE` (default `require`), `CORS_ORIGIN`, `APP_MESSAGE`, `APP_VERSION`, `PORT`.

## Run locally
```
cp .env.example .env      # set DB_PASSWORD
docker compose up --build # web: http://localhost:3000  api: http://localhost:8081
docker images             # check the api image size
```

## Deploy to Azure (replace the <...>)
```
RG=rg-notes; LOC=<allowed-region>
az group create -n $RG -l $LOC

# 1. Frontend: static website on Blob Storage
az storage account create -g $RG -n <storageName> -l $LOC --sku Standard_LRS --kind StorageV2
az storage blob service-properties update --account-name <storageName> --static-website --index-document index.html
az storage account show -g $RG -n <storageName> --query primaryEndpoints.web -o tsv   # = web URL

# 2. Database
az postgres flexible-server create -g $RG -n <pgName> -l $LOC --tier Burstable --sku-name Standard_B1ms \
  --admin-user notesadmin --admin-password '<strong-password>' --public-access 0.0.0.0 --database-name notes

# 3. API image
docker build --platform linux/amd64 -t <dockerhubUser>/notes-api:1.0 ./api
docker push <dockerhubUser>/notes-api:1.0

# 4. Container App (password only as a secret, referenced by env var)
az containerapp env create -g $RG -n notes-env -l $LOC
az containerapp create -g $RG -n notes-api --environment notes-env \
  --image <dockerhubUser>/notes-api:1.0 --target-port 8080 --ingress external \
  --cpu 0.5 --memory 1Gi --min-replicas 1 \
  --secrets db-password='<strong-password>' \
  --env-vars DB_HOST=<pgName>.postgres.database.azure.com DB_NAME=notes DB_USER=notesadmin \
             DB_PASSWORD=secretref:db-password CORS_ORIGIN=<web URL without trailing slash>

# 5. Point the frontend to the API and upload it
#    edit web/config.js -> apiUrl = https://<container app FQDN>
az storage blob upload-batch --account-name <storageName> -s web -d '$web' --overwrite
```

## Clean up (after the video and screenshots)
```
az group delete -n rg-notes --yes
```

## Alternative: everything with Terraform (extra +0.5)
Push the image to Docker Hub first (step 3 above), then:
```
cd infra/terraform
cp terraform.tfvars.example terraform.tfvars   # fill in subscription_id and api_image
export TF_VAR_db_password='<strong-password>'  # never in a file
az login
terraform init
terraform plan
terraform apply       # prints web_url and api_url
terraform destroy     # clean up when done
```
