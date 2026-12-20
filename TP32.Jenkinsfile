pipeline {
    agent any
    options {
        disableConcurrentBuilds()
    }
    triggers {
        githubPush()
    }
    environment {
        COMPOSE_PROJECT_NAME = 'mliaedu-fleet-ci'
        DISCOVERY = 'eureka'
        HTTP_CLIENT = 'feign'
    }
    stages {
        stage('Compilation et tests') {
            steps {
                dir('microservices/fleet-discovery') { sh 'mvn -B verify' }
            }
        }
        stage('SonarQube') {
            steps {
                withCredentials([string(credentialsId: 'mliaedu-sonar-token', variable: 'SONAR_TOKEN')]) {
                    dir('microservices/fleet-discovery') {
                        sh '''
                            set -eu
                            mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                              -Dsonar.projectKey=mliaedu-fleet-ci -Dsonar.qualitygate.wait=true
                        '''
                    }
                }
            }
        }
        stage('Docker Compose') {
            steps {
                withCredentials([
                    string(credentialsId: 'mliaedu-fleet-db-password', variable: 'FLEET_DB_PASSWORD'),
                    string(credentialsId: 'mliaedu-fleet-root-password', variable: 'FLEET_ROOT_PASSWORD')
                ]) {
                    dir('microservices/fleet-discovery') {
                        sh '''
                            set -eu
                            docker compose --profile eureka up -d --build
                            for attempt in $(seq 1 60); do
                                if curl -fsS --max-time 3 http://127.0.0.1:18020/clients; then exit 0; fi
                                sleep 2
                            done
                            docker compose logs --tail=50
                            exit 1
                        '''
                    }
                }
            }
        }
    }
}
