pipeline {
    agent any

    environment {
        SERVICE_NAME = 'my-service'
        ECR_REGISTRY = "${env.AWS_ACCOUNT_ID}.dkr.ecr.${env.AWS_REGION}.amazonaws.com"
        IMAGE_NAME   = "${ECR_REGISTRY}/${SERVICE_NAME}"
        IMAGE_TAG    = "${env.BUILD_NUMBER}-${env.GIT_COMMIT.take(7)}"
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Test') {
            steps {
                sh './mvnw test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Build') {
            steps {
                sh './mvnw package -DskipTests'
            }
        }

        stage('Docker Build & Push') {
            when {
                anyOf {
                    branch 'main'
                    branch 'release/*'
                }
            }
            steps {
                script {
                    sh """
                        aws ecr get-login-password --region ${env.AWS_REGION} \
                          | docker login --username AWS --password-stdin ${ECR_REGISTRY}

                        docker build -t ${IMAGE_NAME}:${IMAGE_TAG} .
                        docker tag  ${IMAGE_NAME}:${IMAGE_TAG} ${IMAGE_NAME}:latest
                        docker push ${IMAGE_NAME}:${IMAGE_TAG}
                        docker push ${IMAGE_NAME}:latest
                    """
                }
            }
        }

        stage('Deploy to ECS (Staging)') {
            when { branch 'main' }
            steps {
                sh """
                    aws ecs update-service \
                      --cluster staging-cluster \
                      --service ${SERVICE_NAME} \
                      --force-new-deployment \
                      --region ${env.AWS_REGION}

                    aws ecs wait services-stable \
                      --cluster staging-cluster \
                      --services ${SERVICE_NAME} \
                      --region ${env.AWS_REGION}
                """
            }
        }

        stage('Deploy to ECS (Production)') {
            when { branch 'release/*' }
            input {
                message "Deploy to Production?"
                ok "Deploy"
            }
            steps {
                sh """
                    aws ecs update-service \
                      --cluster prod-cluster \
                      --service ${SERVICE_NAME} \
                      --force-new-deployment \
                      --region ${env.AWS_REGION}

                    aws ecs wait services-stable \
                      --cluster prod-cluster \
                      --services ${SERVICE_NAME} \
                      --region ${env.AWS_REGION}
                """
            }
        }
    }

    post {
        failure {
            echo "Pipeline failed — notifying team"
        }
        success {
            echo "Deployed ${IMAGE_TAG} successfully"
        }
    }
}
