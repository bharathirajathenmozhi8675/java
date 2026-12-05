pipeline {
    agent any

    triggers { pollSCM('H/2 * * * *') }

    environment {
        DB_URL      = credentials('DB_URL')
        DB_USERNAME = credentials('DB_USERNAME')
        DB_PASSWORD = credentials('DB_PASSWORD')
        JWT_SECRET  = credentials('JWT_SECRET')
    }


    stages {
        stage('Build') {
            steps {
                dir('carvingcatch') {
                    bat 'mvnw.cmd clean package -DskipTests'
                }
            }
        }
        pipeline {
            agent any

            triggers { pollSCM('H/2 * * * *') }

            environment {
                PATH        = "C:\\Users\\bhara\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin;${env.PATH}"
                DB_URL      = credentials('DB_URL')
                DB_USERNAME = credentials('DB_USERNAME')
                DB_PASSWORD = credentials('DB_PASSWORD')
                JWT_SECRET  = credentials('JWT_SECRET')
            }

            stages {
                stage('Build') {
                    steps {
                        dir('carvingcatch') {
                            bat 'mvnw.cmd clean package -DskipTests'
                        }
                    }
                }
                stage('Docker Build') {
                    steps {
                        dir('carvingcatch') {
                            bat 'docker build -t carvingcatch-backend:%BUILD_NUMBER% -t carvingcatch-backend:latest .'
                        }
                    }
                }
                stage('Deploy') {
                    environment { JENKINS_NODE_COOKIE = 'dontKillMe' }
                    steps {
                        // ippo irukkura Deploy lines appadiye irukkattum
                    }
                }
            }
        }
        stage('Deploy') {
            environment { JENKINS_NODE_COOKIE = 'dontKillMe' }
            steps {
                powershell 'Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }; Start-Sleep 5; exit 0'
                bat 'if not exist C:\\deploy mkdir C:\\deploy'
                bat 'copy /Y /B carvingcatch\\target\\carvingcatch-0.0.1-SNAPSHOT.jar C:\\deploy\\app.jar'
                powershell 'Start-Process java -ArgumentList "-jar","app.jar","--server.port=8081" -WorkingDirectory C:\\deploy -RedirectStandardOutput C:\\deploy\\app.log -RedirectStandardError C:\\deploy\\error.log'
            }
        }
    }
}