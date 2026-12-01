# Google Cloud version

Same app, different provider: Cloud Storage (frontend) -> Cloud Run (API) -> Cloud SQL for PostgreSQL.
The DB password lives in Secret Manager and reaches the container as the `DB_PASSWORD` env var.
The image is stored in Artifact Registry. No application code changes are needed.

## Steps
1. Create a project in console.cloud.google.com with billing enabled (free trial). Note the **project ID**.
2. Install the `gcloud` CLI and Terraform, then:
   ```
   gcloud auth login
   gcloud auth application-default login
   gcloud config set project <PROJECT_ID>
   gcloud services enable run.googleapis.com sqladmin.googleapis.com \
     secretmanager.googleapis.com artifactregistry.googleapis.com
   ```
3. Create the registry first:
   ```
   cd infra/gcp
   cp terraform.tfvars.example terraform.tfvars    # fill in project_id
   export TF_VAR_db_password='<strong-password>'
   terraform init
   terraform apply -target=google_artifact_registry_repository.repo
   ```
4. Build and push the image:
   ```
   gcloud auth configure-docker europe-west1-docker.pkg.dev
   docker build --platform linux/amd64 -t europe-west1-docker.pkg.dev/<PROJECT_ID>/notes/notes-api:1.0 ../../api
   docker push europe-west1-docker.pkg.dev/<PROJECT_ID>/notes/notes-api:1.0
   ```
5. Deploy everything (Cloud SQL takes about 10 minutes):
   ```
   terraform apply
   ```
   It prints `web_url` and `api_url`.
6. After the video and screenshots: `terraform destroy`.

## Notes for the video (production improvements)
Cloud SQL is open to 0.0.0.0/0 (TLS required) to keep the demo simple: in production use a private IP with Serverless VPC access or the Cloud SQL connector, a custom domain with HTTPS in front of the bucket (load balancer + CDN), monitoring and alerts, backups and a remote Terraform state.
