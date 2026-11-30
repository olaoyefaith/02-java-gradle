
pipeline {
    agent none

    options {
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
    }

    stages {

        stage('Build and test') {
            agent {
                label 'build'
            }

            steps {
                checkout scm

                echo 'Checking Java and Gradle versions'

                sh '''
                    java -version
                    gradle --version
                '''

                echo 'Building application and running tests'

                retry(2) {
                    sh 'gradle clean test jar'
                }

                echo 'Verifying generated JAR'

                sh '''
                    set -eu
                    ls -lh build/libs/
                    test -f build/libs/inventory-service-1.0.0.jar
                '''

                stash(
                    name: 'app-source',
                    includes: 'Dockerfile,build.gradle,settings.gradle,src/**'
                )

                stash(
                    name: 'app-jar',
                    includes: 'build/libs/inventory-service-1.0.0.jar'
                )
            }

            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: 'build/test-results/test/*.xml'
                    )
                }
            }
        }

        stage('Build image and deploy') {
            agent {
                label 'docker'
            }

            steps {
                unstash 'app-source'
                unstash 'app-jar'

                echo 'Checking Docker availability'

                sh '''
                    set -eu
                    docker version
                    docker info
                '''

                script {
                    env.IMAGE = "internship-inventory:${BUILD_NUMBER}"
                }

                echo "Building Docker image: ${IMAGE}"

                sh '''
                    set -eu
                    docker build --pull -t "$IMAGE" .
                '''

                echo 'Verifying image was created'

                sh '''
                    set -eu
                    docker image inspect "$IMAGE"
                '''

                echo 'Deploying application'

                sh '''
                    set -eu

                    docker rm -f inventory-web 2>/dev/null || true

                    docker run -d \
                      --name inventory-web \
                      --restart unless-stopped \
                      -p 8080:8080 \
                      "$IMAGE"
                '''

                echo 'Waiting for application health status'

                sh '''
                    set -eu

                    for i in $(seq 1 30); do
                        STATUS=$(docker inspect \
                          --format '{{.State.Health.Status}}' inventory-web \
                          2>/dev/null || echo "starting")

                        echo "Health status: $STATUS"

                        if [ "$STATUS" = "healthy" ]; then
                            echo "Deployment is healthy"
                            exit 0
                        fi

                        if [ "$STATUS" = "unhealthy" ]; then
                            echo "Application is unhealthy"
                            docker logs inventory-web || true
                            exit 1
                        fi

                        sleep 2
                    done

                    docker logs inventory-web || true
                    echo "Application health check timed out"
                    exit 1
                '''
            }
        }
    }
}

