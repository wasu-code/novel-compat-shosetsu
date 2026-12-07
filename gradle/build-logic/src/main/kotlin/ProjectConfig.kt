import org.gradle.api.Project
import java.util.Properties

/** Values from /project.properties. */
internal class ProjectConfig(
    val namespace: String,
    val extensionPackage: String,
    val labelPrefix: String,
) {
    /** Android namespace / base applicationId shared by all extensions: "<namespace>.<extensionPackage>". */
    val extensionNamespace: String get() = "$namespace.$extensionPackage"

    /** Prefix of published APK file names; dots are replaced so a dotted extensionPackage stays filename-friendly. */
    val apkPrefix: String get() = extensionPackage.replace('.', '-')
}

/** First segments of `extensionPackage` that would collide with the namespaces of :core, :utils and :lib:*. */
private val RESERVED_MODULE_SEGMENTS = setOf("core", "utils", "lib")

private val NAMESPACE_REGEX = Regex("""[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)*""")

internal fun Project.projectConfig(): ProjectConfig {
    // providers.fileContents() (instead of File.readText()) lets Gradle track the file as a build input.
    val text = providers.fileContents(rootProject.layout.projectDirectory.file("project.properties")).asText.get()
    val props = Properties().apply { load(text.reader()) }

    fun required(key: String) = props.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() }
        ?: error("project.properties: '$key' is missing or empty")

    return ProjectConfig(
        namespace = required("namespace").also {
            check(NAMESPACE_REGEX.matches(it)) { "project.properties: namespace '$it' is not a valid package name" }
        },
        extensionPackage = required("extensionPackage").also {
            check(NAMESPACE_REGEX.matches(it)) { "project.properties: extensionPackage '$it' is not a valid package name" }
            check(it.substringBefore('.') !in RESERVED_MODULE_SEGMENTS) {
                "project.properties: extensionPackage '$it' must not start with one of $RESERVED_MODULE_SEGMENTS"
            }
        },
        labelPrefix = required("labelPrefix"),
    )
}
