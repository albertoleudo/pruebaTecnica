#!/usr/bin/env bash
set -e
REGION=us-east-1
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
IMAGE_NAME=btg-fondos-backend
TAG=latest
REPO_URI=${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/${IMAGE_NAME}

# Build jar
./gradlew clean bootJar

# Build docker image
docker build -t ${IMAGE_NAME}:${TAG} .

# Create ECR repo if not exists
aws ecr describe-repositories --repository-names ${IMAGE_NAME} --region ${REGION} || \
  aws ecr create-repository --repository-name ${IMAGE_NAME} --region ${REGION}

# Login & push
aws ecr get-login-password --region ${REGION} | docker login --username AWS --password-stdin ${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com
docker tag ${IMAGE_NAME}:${TAG} ${REPO_URI}:${TAG}
docker push ${REPO_URI}:${TAG}

echo "Pushed ${REPO_URI}:${TAG}"
