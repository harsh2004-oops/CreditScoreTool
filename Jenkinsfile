// Declarative pipeline: build + test with Maven, coverage report, Docker images.
pipeline {
    agent any
    tools { maven 'Maven-3.8'; jdk 'JDK-11' }
    environment {
        SERVICES = 'api-gateway user-service data-collection-service credit-scoring-service report-service'
    }
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build & Test') {
            steps { sh 'mvn -B clean verify' }      // JUnit + Mockito tests, JaCoCo report in target/site/jacoco
            post { always { junit '**/target/surefire-reports/*.xml' } }
        }
        stage('Static Analysis') {
            when { expression { return env.SONAR_HOST_URL != null } }
            steps { sh 'mvn -B sonar:sonar' }       // SonarQube reads the JaCoCo coverage report
        }
        stage('Docker Images') {
            steps {
                script {
                    env.SERVICES.split(' ').each { svc ->
                        sh "docker build --build-arg SERVICE=${svc} -t creditscore/${svc}:${env.BUILD_NUMBER} ."
                    }
                }
            }
        }
    }
}
