pipeline {
    agent any
    options {
        disableConcurrentBuilds()
    }
    triggers {
        githubPush()
    }
    environment {
        APP_IMAGE = 'mliaedu/jenkins-tp30'
        APP_CONTAINER = 'mliaedu-jenkins-tp30'
        APP_PORT = '18030'
    }
    stages {
        stage('Vérification Maven') {
            steps {
                dir('spring/student-api') { sh 'mvn -B verify' }
            }
            post {
                always { junit 'spring/student-api/target/surefire-reports/*.xml' }
            }
        }
        stage('Image Docker') {
            steps {
                sh 'docker build --tag "$APP_IMAGE:$BUILD_NUMBER" spring/student-api'
            }
        }
        stage('Déploiement local') {
            steps {
                sh '''
                    set -eu
                    if docker container inspect "$APP_CONTAINER" >/dev/null 2>&1; then
                        docker rm -f "$APP_CONTAINER"
                    fi
                    docker run -d --name "$APP_CONTAINER" -p "127.0.0.1:$APP_PORT:8080" "$APP_IMAGE:$BUILD_NUMBER"
                    for attempt in $(seq 1 50); do
                        if curl -fsS --max-time 3 "http://127.0.0.1:$APP_PORT/actuator/health/readiness"; then exit 0; fi
                        sleep 2
                    done
                    docker logs "$APP_CONTAINER"
                    exit 1
                '''
            }
        }
    }
}
