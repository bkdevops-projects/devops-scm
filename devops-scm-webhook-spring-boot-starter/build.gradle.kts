dependencies {
    api("org.springframework.boot:spring-boot-autoconfigure")

    api(project(":devops-scm-api"))
    api(project(":devops-scm-provider:devops-scm-provider-git:devops-scm-provider-tgit"))
    api(project(":devops-scm-provider:devops-scm-provider-git:devops-scm-provider-gitlab"))
    api(project(":devops-scm-provider:devops-scm-provider-git:devops-scm-provider-gitee"))
    api(project(":devops-scm-provider:devops-scm-provider-git:devops-scm-provider-bkcode"))
    api(project(":devops-scm-provider:devops-scm-provider-svn:devops-scm-provider-tsvn"))

    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
}
