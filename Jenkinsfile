pipeline {
    agent any

    environment {
        DOCKERHUB_CREDENTIALS = 'dockerhub-auth' // ID of credentials stored in Jenkins
        DOCKER_IMAGE = "your-username/password-reset-service:${env.BUILD_NUMBER}"
        KUBECONFIG_ID = 'k8s-config' // ID of the secret file in Jenkins
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            steps {
                // Task 2 & 3: Maven handles the automated unit tests
                sh 'mvn clean package'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh "docker build -t ${DOCKER_IMAGE} ."
            }
        }

        stage('Push to Registry') {
            steps {
                withCredentials([usernamePassword(credentialsId: "${DOCKERHUB_CREDENTIALS}", usernameVariable: 'USER', passwordVariable: 'PASS')]) {
                    sh "echo ${PASS} | docker login -u ${USER} --password-stdin"
                    sh "docker push ${DOCKER_IMAGE}"
                }
            }
        }

        stage('Deploy to K8s') {
            steps {
                // Task 4: Deployment to Kubernetes
                configFileProvider([configFile(fileId: "${KUBECONFIG_ID}", variable: 'KUBE_CONFIG')]) {
                    sh "kubectl --kubeconfig=${KUBE_CONFIG} apply -f k8s/deployment.yaml"
                    sh "kubectl --kubeconfig=${KUBE_CONFIG} apply -f k8s/service.yaml"
                    // Update the deployment to use the new image version
                    sh "kubectl --kubeconfig=${KUBE_CONFIG} set image deployment/password-reset-deployment password-reset-app=${DOCKER_IMAGE}"
                }
            }
        }
    }
}