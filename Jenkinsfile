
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
                            variable: 'SONAR_TOKEN'
                        )
                    ]) {
                        bat 'call mvnw.cmd -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=smart-placement-system'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Access Check') {
            steps {
                bat '"C:\\Users\\User\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe" -H npipe:////./pipe/dockerDesktopLinuxEngine version'

                bat '"C:\\Users\\User\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe" -H npipe:////./pipe/dockerDesktopLinuxEngine ps'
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
            echo 'SMART PLACEMENT CI PIPELINE SUCCESSFUL!'
        }

        failure {
            echo 'SMART PLACEMENT CI PIPELINE FAILED!'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}
