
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

        stage('Docker Image Build') {
            steps {
                bat '"C:\\Users\\User\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe" -H npipe:////./pipe/dockerDesktopLinuxEngine build -t smart-placement-system:%BUILD_NUMBER% -t smart-placement-system:latest .'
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
        always {
            script {
                def buildStatus = currentBuild.currentResult ?: 'SUCCESS'

                try {
                    withCredentials([
                        string(
                            credentialsId: 'slack-webhook-url',
                            variable: 'SLACK_WEBHOOK_URL'
                        )
                    ]) {
                        bat "powershell.exe -NoProfile -NonInteractive -ExecutionPolicy Bypass -File scripts\\slack-notify.ps1 -Status ${buildStatus}"
                    }
                } catch (Exception ex) {
                    echo 'Slack notification failed. Check Jenkins credentials and script.'
                }
            }
        }
    }
}
