# Build de Yrelis CoffeeBar (backend Spring Boot)
pipeline {
    agent any

    environment {
        // SonarQube
        SONAR_HOST_URL = 'http://localhost:9000'
        SONAR_TOKEN    = credentials('sonar-token')
        // MySQL de integración
        DB_URL      = 'jdbc:mysql://localhost:3306/yrelis_coffeebar?useSSL=false&serverTimezone=America/Lima'
        DB_USERNAME = 'root'
        DB_PASSWORD = 'root'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B -ntp clean compile'
            }
        }

        stage('Test + Coverage') {
            steps {
                // Ejecuta los tests y valida el umbral de cobertura JaCoCo (>= 60%)
                sh 'mvn -B -ntp verify'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                    archiveArtifacts artifacts: 'target/site/jacoco/*.csv'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('sonar') {
                    sh 'mvn -B -ntp sonar:sonar -Dsonar.host.url=${SONAR_HOST_URL} -Dsonar.token=${SONAR_TOKEN}'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B -ntp package -DskipTests'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Build & Push Docker Image') {
            when {
                branch 'main'
            }
            steps {
                sh 'docker build -t yrelis-coffeebar-backend:${BUILD_NUMBER} .'
                sh 'docker tag yrelis-coffeebar-backend:${BUILD_NUMBER} yrelis-coffeebar-backend:latest'
            }
        }

        stage('Deploy (Docker Compose)') {
            when {
                branch 'main'
            }
            steps {
                sh 'docker compose up -d --build'
            }
        }
    }

    post {
        always {
            cleanWs()
        }
    }
}
