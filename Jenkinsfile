
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo 'GitHub checkout successful'
            }
        }

        stage('Environment Check') {
            steps {
                bat 'java -version'
                bat 'git --version'
            }
        }

        stage('Maven Build') {
            steps {
                bat 'call mvnw.cmd -B -DskipTests clean package'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube-Local') {
                    withCredentials([
                        string(
                            credentialsId: 'sonarqube-token',
                            variable: 'sqp_27b297e245720c11f0202321c89cbb42bda5dbe4'
                        )
                    ]) {
                        bat 'call mvnw.cmd -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=smart-placement-system'
                    }
                }
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts(
                    artifacts: 'target/placement-system-*.jar',
                    fingerprint: true
                )
            }
        }
    }

    post {
        success {
            echo 'SMART PLACEMENT BUILD AND SONARQUBE ANALYSIS SUCCESSFUL!'
        }

        failure {
            echo 'SMART PLACEMENT BUILD OR SONARQUBE ANALYSIS FAILED!'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}
