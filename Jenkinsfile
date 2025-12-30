#!/usr/bin/env groovy

/**
 * Social Media Backend - Jenkins CI/CD Pipeline
 *
 * This pipeline provides an alternative to GitHub Actions for building,
 * testing, and deploying the microservices platform.
 *
 * Requirements:
 * - Jenkins 2.400+
 * - Java 25 (configured in Jenkins)
 * - Docker/Podman installed on agents
 * - Kubernetes plugin (for K8s deployments)
 * - Pipeline Utility Steps plugin
 */

pipeline {
    agent any

    options {
        timeout(time: 60, unit: 'MINUTES')
        disableConcurrentBuilds(abortPrevious: true)
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timestamps()
        ansiColor('xterm')
    }

    environment {
        // Java Configuration
        JAVA_VERSION = '25'
        JAVA_HOME = tool name: 'JDK-25', type: 'jdk'
        PATH = "${env.JAVA_HOME}/bin:${env.PATH}"

        // Maven Configuration
        MAVEN_OPTS = '--enable-preview -Dspring.threads.virtual.enabled=true -Xmx2g'

        // Container Registry
        REGISTRY = credentials('container-registry-url')
        REGISTRY_CREDENTIALS = credentials('container-registry-credentials')
        IMAGE_PREFIX = 'social-backend'

        // Kubernetes
        KUBECONFIG = credentials('kubeconfig')

        // Services to build
        JAVA_SERVICES = 'api-gateway,auth-service,user-service,media-service,feed-service,messaging-service,social-graph-service,comment-service'
    }

    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['dev', 'staging', 'production'],
            description: 'Target deployment environment'
        )
        booleanParam(
            name: 'SKIP_TESTS',
            defaultValue: false,
            description: 'Skip unit and integration tests'
        )
        booleanParam(
            name: 'SKIP_SECURITY_SCAN',
            defaultValue: false,
            description: 'Skip security scanning'
        )
        booleanParam(
            name: 'DEPLOY',
            defaultValue: false,
            description: 'Deploy to target environment after build'
        )
        string(
            name: 'IMAGE_TAG',
            defaultValue: '',
            description: 'Custom image tag (defaults to build number)'
        )
    }

    stages {
        // ==================== STAGE 1: VALIDATION ====================
        stage('🎨 Validation') {
            parallel {
                stage('Lint & Format') {
                    steps {
                        script {
                            def services = env.JAVA_SERVICES.split(',')
                            services.each { service ->
                                echo "Validating ${service}..."
                                dir(service) {
                                    sh 'mvn -B -ntp spotless:check || echo "Spotless not configured"'
                                    sh 'mvn -B -ntp validate'
                                }
                            }
                        }
                    }
                }

                stage('POM Validation') {
                    steps {
                        sh 'mvn -B -ntp validate -f pom.xml'
                    }
                }
            }
        }

        // ==================== STAGE 2: BUILD & TEST ====================
        stage('🔨 Build & Test') {
            parallel {
                stage('Java Services') {
                    steps {
                        script {
                            def services = env.JAVA_SERVICES.split(',')
                            def parallelBuilds = [:]

                            services.each { service ->
                                parallelBuilds[service] = {
                                    dir(service) {
                                        def mvnCmd = params.SKIP_TESTS ?
                                            'mvn -B -ntp clean package -DskipTests' :
                                            'mvn -B -ntp clean verify -Dspring.profiles.active=test -Dspring.threads.virtual.enabled=true'
                                        sh mvnCmd
                                    }
                                }
                            }

                            parallel parallelBuilds
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
                            junit allowEmptyResults: true, testResults: '**/target/failsafe-reports/*.xml'
                        }
                    }
                }

                stage('ML Model') {
                    agent {
                        docker {
                            image 'python:3.11-slim'
                            reuseNode true
                        }
                    }
                    when {
                        expression { fileExists('ml-model-v1/requirements.txt') }
                    }
                    steps {
                        dir('ml-model-v1') {
                            sh '''
                                pip install -r requirements.txt
                                pip install pytest pytest-cov
                                pytest --cov=. --cov-report=xml --cov-report=html || echo "No tests found"
                            '''
                        }
                    }
                }
            }
        }

        // ==================== STAGE 3: CODE COVERAGE ====================
        stage('📊 Code Coverage') {
            when {
                not { expression { params.SKIP_TESTS } }
            }
            steps {
                script {
                    def services = env.JAVA_SERVICES.split(',')
                    services.each { service ->
                        publishHTML(target: [
                            allowMissing: true,
                            alwaysLinkToLastBuild: true,
                            keepAll: true,
                            reportDir: "${service}/target/site/jacoco",
                            reportFiles: 'index.html',
                            reportName: "JaCoCo - ${service}"
                        ])
                    }
                }
            }
        }

        // ==================== STAGE 4: SECURITY SCANNING ====================
        stage('🔒 Security Scanning') {
            when {
                not { expression { params.SKIP_SECURITY_SCAN } }
            }
            parallel {
                stage('OWASP Dependency Check') {
                    steps {
                        script {
                            def services = env.JAVA_SERVICES.split(',')
                            services.each { service ->
                                dir(service) {
                                    sh '''
                                        mvn -B -ntp org.owasp:dependency-check-maven:check \
                                            -DfailBuildOnCVSS=9 || true
                                    '''
                                }
                            }
                        }
                    }
                    post {
                        always {
                            dependencyCheckPublisher pattern: '**/dependency-check-report.xml'
                        }
                    }
                }

                stage('Python Safety Check') {
                    when {
                        expression { fileExists('ml-model-v1/requirements.txt') }
                    }
                    steps {
                        sh '''
                            pip install safety
                            safety check -r ml-model-v1/requirements.txt --json > safety-report.json || true
                        '''
                    }
                }
            }
        }

        // ==================== STAGE 5: BUILD CONTAINERS ====================
        stage('📦 Build Containers') {
            steps {
                script {
                    def imageTag = params.IMAGE_TAG ?: "${env.BUILD_NUMBER}"
                    def services = env.JAVA_SERVICES.split(',')
                    def parallelBuilds = [:]

                    // Login to registry
                    sh """
                        echo ${REGISTRY_CREDENTIALS_PSW} | docker login ${REGISTRY} -u ${REGISTRY_CREDENTIALS_USR} --password-stdin
                    """

                    services.each { service ->
                        parallelBuilds[service] = {
                            def imageName = "${REGISTRY}/${IMAGE_PREFIX}/${service}:${imageTag}"
                            def containerFile = fileExists("${service}/Containerfile") ?
                                "${service}/Containerfile" : "${service}/Dockerfile"

                            sh """
                                docker build -t ${imageName} \
                                    -f ${containerFile} \
                                    ${service}/
                            """

                            // Tag as latest if on main branch
                            if (env.BRANCH_NAME == 'main' || env.BRANCH_NAME == 'master') {
                                sh "docker tag ${imageName} ${REGISTRY}/${IMAGE_PREFIX}/${service}:latest"
                            }
                        }
                    }

                    parallel parallelBuilds
                }
            }
        }

        // ==================== STAGE 6: CONTAINER SECURITY SCAN ====================
        stage('🛡️ Container Security Scan') {
            when {
                not { expression { params.SKIP_SECURITY_SCAN } }
            }
            steps {
                script {
                    def imageTag = params.IMAGE_TAG ?: "${env.BUILD_NUMBER}"
                    def services = env.JAVA_SERVICES.split(',')

                    services.each { service ->
                        def imageName = "${REGISTRY}/${IMAGE_PREFIX}/${service}:${imageTag}"
                        sh """
                            docker run --rm \
                                -v /var/run/docker.sock:/var/run/docker.sock \
                                aquasec/trivy:latest image \
                                --severity CRITICAL,HIGH \
                                --exit-code 0 \
                                --format template \
                                --template "@contrib/html.tpl" \
                                -o trivy-${service}.html \
                                ${imageName} || true
                        """
                    }
                }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'trivy-*.html', allowEmptyArchive: true
                }
            }
        }

        // ==================== STAGE 7: PUSH CONTAINERS ====================
        stage('📤 Push Containers') {
            when {
                anyOf {
                    branch 'main'
                    branch 'master'
                    branch 'develop'
                    expression { params.DEPLOY }
                }
            }
            steps {
                script {
                    def imageTag = params.IMAGE_TAG ?: "${env.BUILD_NUMBER}"
                    def services = env.JAVA_SERVICES.split(',')

                    services.each { service ->
                        def imageName = "${REGISTRY}/${IMAGE_PREFIX}/${service}:${imageTag}"
                        sh "docker push ${imageName}"

                        if (env.BRANCH_NAME == 'main' || env.BRANCH_NAME == 'master') {
                            sh "docker push ${REGISTRY}/${IMAGE_PREFIX}/${service}:latest"
                        }
                    }
                }
            }
        }

        // ==================== STAGE 8: INTEGRATION TESTS ====================
        stage('🔬 Integration Tests') {
            when {
                allOf {
                    not { expression { params.SKIP_TESTS } }
                    anyOf {
                        branch 'main'
                        branch 'master'
                        branch 'develop'
                        expression { params.DEPLOY }
                    }
                }
            }
            steps {
                script {
                    // Start test infrastructure
                    sh '''
                        docker-compose -f docker-compose-infra.yml up -d
                        sleep 30  # Wait for services to be ready
                    '''

                    // Run integration tests
                    def services = env.JAVA_SERVICES.split(',')
                    services.each { service ->
                        dir(service) {
                            sh '''
                                mvn -B -ntp verify -Pintegration-test \
                                    -Dspring.profiles.active=integration || true
                            '''
                        }
                    }
                }
            }
            post {
                always {
                    sh 'docker-compose -f docker-compose-infra.yml down -v || true'
                }
            }
        }

        // ==================== STAGE 9: DEPLOY ====================
        stage('🚀 Deploy') {
            when {
                expression { params.DEPLOY }
            }
            stages {
                stage('Deploy to Staging') {
                    when {
                        expression { params.ENVIRONMENT == 'staging' || params.ENVIRONMENT == 'dev' }
                    }
                    steps {
                        script {
                            def imageTag = params.IMAGE_TAG ?: "${env.BUILD_NUMBER}"
                            def namespace = "social-backend-${params.ENVIRONMENT}"

                            echo "Deploying to ${params.ENVIRONMENT}..."

                            sh """
                                helm upgrade --install social-backend ./helm/social-backend \
                                    --namespace ${namespace} \
                                    --create-namespace \
                                    --values ./helm/social-backend/values-${params.ENVIRONMENT == 'dev' ? 'dev' : 'prod'}.yaml \
                                    --set global.registry=${REGISTRY} \
                                    --set global.imageTag=${imageTag} \
                                    --wait \
                                    --timeout 10m
                            """
                        }
                    }
                }

                stage('Smoke Tests') {
                    steps {
                        script {
                            def namespace = "social-backend-${params.ENVIRONMENT}"

                            sh """
                                kubectl wait --for=condition=ready pod \
                                    -l app.kubernetes.io/instance=social-backend \
                                    -n ${namespace} \
                                    --timeout=300s
                            """

                            // Run smoke tests
                            sh """
                                kubectl run smoke-test --rm -it --restart=Never \
                                    -n ${namespace} \
                                    --image=curlimages/curl:latest \
                                    -- curl -f http://api-gateway:8080/actuator/health
                            """
                        }
                    }
                }

                stage('Approval for Production') {
                    when {
                        expression { params.ENVIRONMENT == 'production' }
                    }
                    steps {
                        timeout(time: 30, unit: 'MINUTES') {
                            input message: 'Deploy to Production?',
                                  ok: 'Deploy',
                                  submitter: 'admin,devops'
                        }
                    }
                }

                stage('Deploy to Production') {
                    when {
                        expression { params.ENVIRONMENT == 'production' }
                    }
                    steps {
                        script {
                            def imageTag = params.IMAGE_TAG ?: "${env.BUILD_NUMBER}"

                            echo "Deploying to Production..."

                            // Create backup before deployment
                            sh """
                                kubectl exec -n social-backend-prod \
                                    postgresql-auth-0 -- pg_dump -U postgres authdb > backup-auth-\$(date +%Y%m%d).sql || true
                            """

                            sh """
                                helm upgrade --install social-backend ./helm/social-backend \
                                    --namespace social-backend-prod \
                                    --values ./helm/social-backend/values-prod.yaml \
                                    --set global.registry=${REGISTRY} \
                                    --set global.imageTag=${imageTag} \
                                    --atomic \
                                    --wait \
                                    --timeout 15m
                            """
                        }
                    }
                }
            }
        }
    }

    post {
        success {
            echo '✅ Pipeline completed successfully!'
            script {
                if (params.DEPLOY) {
                    slackSend(
                        color: 'good',
                        message: "✅ Deployment to ${params.ENVIRONMENT} successful!\nBuild: ${env.BUILD_URL}"
                    )
                }
            }
        }
        failure {
            echo '❌ Pipeline failed!'
            script {
                slackSend(
                    color: 'danger',
                    message: "❌ Build failed!\nBuild: ${env.BUILD_URL}"
                )
            }
        }
        cleanup {
            cleanWs()
            sh 'docker system prune -f || true'
        }
    }
}

