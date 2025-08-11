plugins {
	java
	id("org.springframework.boot") version "3.5.4"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.fahad"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	runtimeOnly("com.mysql:mysql-connector-j")
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
}


// Ensure bootJar task is used and not plain jar
tasks.getByName<Jar>("jar") {
	enabled = false
}

tasks.getByName<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
	enabled = true
}

tasks.register("deploy") {
	group = "deployment"
	description = "Build application, create Docker image in minikube, and deploy to Kubernetes"
	
	dependsOn("bootJar")
	
	doLast {
		// Build the application first (already done via dependsOn)
		println("✓ Application built successfully")
		
		// Get project version for Docker tag
		val projectVersion = project.version.toString()
		
		// Set minikube docker environment and build Docker image
		exec {
			commandLine("bash", "-c", """
				eval ${'$'}(minikube -p minikube docker-env) && \
				docker build -t blog-app:$projectVersion .
			""".trimIndent())
		}
		println("✓ Docker image built in minikube with tag: blog-app:$projectVersion")
		
		 // Apply the deployment manifest
		exec {
			commandLine("kubectl", "apply", "-f", "blog-backend-manifests.yaml")
		}
		println("✓ Deployment manifest applied")
		
		// Wait for rollout to complete
		exec {
			commandLine("kubectl", "rollout", "status", "deployment/blog-backend", "--timeout=300s")
		}
		println("✓ Deployment completed successfully")
	}
}

tasks.register("undeploy") {
	group = "deployment"
	description = "Delete the blog backend deployment from Kubernetes"
	
	doLast {
		// Delete the deployment manifest
		exec {
			commandLine("kubectl", "delete", "-f", "blog-backend-manifests.yaml", "--ignore-not-found=true")
		}
		println("✓ Blog backend deployment deleted successfully")
	}
}

tasks.register("cleanupMysql") {
	group = "deployment"
	description = "Delete MySQL StatefulSet, PVC, and PV resources"
	
	doLast {
		println("🗑️ Cleaning up MySQL resources...")
		
		// Delete StatefulSet first
		exec {
			commandLine("kubectl", "delete", "statefulset", "blog-db", "--ignore-not-found=true")
		}
		println("✓ StatefulSet blog-db deleted")
		
		// Delete PVC
		exec {
			commandLine("kubectl", "delete", "pvc", "mysql-pvc", "--ignore-not-found=true")
		}
		println("✓ PVC mysql-pvc deleted")
		
		// Delete PV
		exec {
			commandLine("kubectl", "delete", "pv", "mysql-pv", "--ignore-not-found=true")
		}
		println("✓ PV mysql-pv deleted")
		
		println("✅ MySQL cleanup completed")
	}
}

tasks.register("configureMysql") {
	group = "deployment"
	description = "Apply blog database manifest to configure MySQL"
	
	dependsOn("cleanupMysql")
	
	doLast {
		println("📦 Configuring MySQL database...")
		
		// Apply the blog database manifest
		exec {
			commandLine("kubectl", "apply", "-f", "blog-db-manifests.yaml")
		}
		println("✓ Blog database manifest applied")
		
		// Wait for StatefulSet to be ready
		println("⏳ Waiting for MySQL StatefulSet to be ready...")
		exec {
			commandLine("kubectl", "rollout", "status", "statefulset/blog-db", "--timeout=300s")
		}
		
		println("✅ MySQL configuration completed successfully")
	}
}

