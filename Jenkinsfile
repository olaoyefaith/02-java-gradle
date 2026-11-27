pipeline {
    agent none

    options {
        timestamps()
    }

    stages {
        stage('Build and test') {
            agent {
                label 'build'
            }

            steps {
                checkout scm
                sh 'gradle clean test jar'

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
                    junit allowEmptyResults: true,
                          testResults: 'build/test-results/test/*.xml'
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

                sh '''
                    set -eu
                    IMAGE="internship-inventory:${BUILD_NUMBER}"

                    docker build -t "$IMAGE" .
                    docker rm -f inventory-web 2>/dev/null || true

                    docker run -d \
                      --name inventory-web \
                      --restart unless-stopped \
                      -p 8080:8080 \
                      "$IMAGE"

                    for i in $(seq 1 30); do
                      STATUS=$(docker inspect \
                        --format '{{.State.Health.Status}}' inventory-web)

                      if [ "$STATUS" = "healthy" ]; then
                        echo "Deployment is healthy"
                        exit 0
                      fi

                      sleep 2
                    done

                    docker logs inventory-web || true
                    echo "Container did not become healthy"
                    exit 1
                '''
            }
        }
    }
}
