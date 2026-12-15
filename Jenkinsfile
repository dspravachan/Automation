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
            echo 'SMART PLACEMENT BUILD SUCCESSFUL!'
        }

        failure {
            echo 'SMART PLACEMENT BUILD FAILED!'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}