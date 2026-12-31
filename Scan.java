import com.ibm.output.cyclondx.CBOMOutputFile;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import org.cyclonedx.Version;
import org.cyclonedx.generators.BomGeneratorFactory;
import org.pqca.scanning.SourceModule;
import org.pqca.scanning.java.JavaScannerService;

/** Scans the main Java sources of a checkout: Scan ROOT JAR_LIST OUT.json */
public class Scan {
    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]).toRealPath();
        List<Path> files;
        try (Stream<Path> s = Files.walk(root)) {
            files = s.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> root.relativize(p).toString().contains("src/main/java"))
                    .filter(p -> !p.endsWith("module-info.java") && !p.endsWith("package-info.java"))
                    .sorted().toList();
        }
        var scanner = new JavaScannerService(root.toFile());
        for (String jar : Files.readAllLines(Path.of(a[1]))) scanner.addJavaDependencyJar(jar);
        var out = new CBOMOutputFile();
        var r = scanner.scan(List.of(new SourceModule(root, files)), out::add);
        Files.writeString(Path.of(a[2]), BomGeneratorFactory.createJson(Version.VERSION_16, out.getBom()).toJsonString());
        System.out.println("files=" + files.size() + " " + r);
    }
}
