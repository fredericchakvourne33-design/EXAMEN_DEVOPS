pipeline {
    agent any

    environment {
        DOCKER_REGISTRY = 'your-registry.com'
        DOCKER_IMAGE_LIVRE = "${DOCKER_REGISTRY}/livre-service:${BUILD_NUMBER}"
        DOCKER_IMAGE_UTILISATEUR = "${DOCKER_REGISTRY}/utilisateur-service:${BUILD_NUMBER}"
        DOCKER_IMAGE_EMPRUNT = "${DOCKER_REGISTRY}/emprunt-service:${BUILD_NUMBER}"
        DOCKER_IMAGE_FRONTEND = "${DOCKER_REGISTRY}/frontend:${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', 
                    url: 'https://github.com/votre-repo/bibliotheque-numerique.git'
            }
        }

        stage('Build Backend Services') {
            parallel {
                stage('Build Livre Service') {
                    steps {
                        dir('backend/livre-service') {
                            sh 'chmod +x mvnw'
                            sh './mvnw clean package -DskipTests'
                        }
                    }
                }
                stage('Build Utilisateur Service') {
                    steps {
                        dir('backend/utilisateur-service') {
                            sh 'chmod +x mvnw'
                            sh './mvnw clean package -DskipTests'
                        }
                    }
                }
                stage('Build Emprunt Service') {
                    steps {
                        dir('backend/emprunt-service') {
                            sh 'chmod +x mvnw'
                            sh './mvnw clean package -DskipTests'
                        }
                    }
                }
            }
        }

        stage('Build Frontend') {
            steps {
                dir('frontend') {
                    sh 'npm install'
                    sh 'npm run build'
                }
            }
        }

        stage('Run Tests') {
            parallel {
                stage('Test Livre Service') {
                    steps {
                        dir('backend/livre-service') {
                            sh './mvnw test'
                        }
                    }
                }
                stage('Test Utilisateur Service') {
                    steps {
                        dir('backend/utilisateur-service') {
                            sh './mvnw test'
                        }
                    }
                }
                stage('Test Emprunt Service') {
                    steps {
                        dir('backend/emprunt-service') {
                            sh './mvnw test'
                        }
                    }
                }
                stage('Test Frontend') {
                    steps {
                        dir('frontend') {
                            sh 'npm test -- --watchAll=false'
                        }
                    }
                }
            }
        }

        stage('Build Docker Images') {
            parallel {
                stage('Build Livre Docker Image') {
                    steps {
                        dir('backend/livre-service') {
                            script {
                                docker.build("livre-service:${BUILD_NUMBER}")
                            }
                        }
                    }
                }
                stage('Build Utilisateur Docker Image') {
                    steps {
                        dir('backend/utilisateur-service') {
                            script {
                                docker.build("utilisateur-service:${BUILD_NUMBER}")
                            }
                        }
                    }
                }
                stage('Build Emprunt Docker Image') {
                    steps {
                        dir('backend/emprunt-service') {
                            script {
                                docker.build("emprunt-service:${BUILD_NUMBER}")
                            }
                        }
                    }
                }
                stage('Build Frontend Docker Image') {
                    steps {
                        dir('frontend') {
                            script {
                                docker.build("frontend:${BUILD_NUMBER}")
                            }
                        }
                    }
                }
            }
        }

        stage('Push Docker Images') {
            when {
                branch 'main'
            }
            steps {
                script {
                    docker.withRegistry("https://${DOCKER_REGISTRY}", 'docker-credentials') {
                        docker.image("livre-service:${BUILD_NUMBER}").push()
                        docker.image("utilisateur-service:${BUILD_NUMBER}").push()
                        docker.image("emprunt-service:${BUILD_NUMBER}").push()
                        docker.image("frontend:${BUILD_NUMBER}").push()
                    }
                }
            }
        }

        stage('Deploy with Docker Compose') {
            when {
                branch 'main'
            }
            steps {
                script {
                    sh '''
                        export IMAGE_TAG=${BUILD_NUMBER}
                        docker-compose down
                        docker-compose up -d
                    '''
                }
            }
        }

        stage('Health Check') {
            steps {
                script {
                    sh '''
                        sleep 30
                        curl -f http://localhost:8081/api/livres || exit 1
                        curl -f http://localhost:8082/api/utilisateurs || exit 1
                        curl -f http://localhost:8083/api/emprunts || exit 1
                        curl -f http://localhost || exit 1
                    '''
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                script {
                    sh '''
                        sonar-scanner \
                          -Dsonar.projectKey=bibliotheque-numerique \
                          -Dsonar.sources=. \
                          -Dsonar.host.url=http://sonarqube:9000 \
                          -Dsonar.login=${SONAR_TOKEN}
                    '''
                }
            }
        }
    }

    post {
        always {
            cleanWs()
        }
        success {
            echo 'Pipeline executed successfully!'
            slackSend(
                color: 'good',
                message: "✅ Build ${BUILD_NUMBER} succeeded! Application deployed successfully."
            )
        }
        failure {
            echo 'Pipeline failed!'
            slackSend(
                color: 'danger',
                message: "❌ Build ${BUILD_NUMBER} failed. Check Jenkins for details."
            )
        }
    }
}