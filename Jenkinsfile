pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    stages {

        stage('Build & Test') {
            steps {
                bat 'mvn clean test'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'target/**/*', fingerprint: true
        }
    }
}
