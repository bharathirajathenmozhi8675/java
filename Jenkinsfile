pipeline {
    agent any
    stages {
        stage('Build') {
            steps {
                dir('carvingcatch') {
                    bat 'mvnw.cmd clean package -DskipTests'
                }
            }
        }
    }
}