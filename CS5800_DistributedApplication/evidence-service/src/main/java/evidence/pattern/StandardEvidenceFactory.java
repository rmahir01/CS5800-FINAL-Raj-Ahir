//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.pattern;

import evidence.model.Evidence;
import evidence.model.EvidenceStatus;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;

@Component
public class StandardEvidenceFactory extends EvidenceFactory {

    private final HashingStrategy hashingStrategy;

    public StandardEvidenceFactory(HashingStrategy hashingStrategy) {
        this.hashingStrategy = hashingStrategy;
    }

    @Override
    public Evidence createEvidence(
            String fileName,
            String description,
            String filePath
    ) throws IOException {

        Path path = Path.of(filePath)
                .toAbsolutePath()
                .normalize();

        if (!java.nio.file.Files.isRegularFile(path)
                || !java.nio.file.Files.isReadable(path)) {
            throw new IOException(
                    "Evidence file does not exist or cannot be read: " + path
            );
        }

        String hash = hashingStrategy.calculateHash(path);

        return new Evidence(
                0,
                fileName,
                description,
                path.toString(),
                hash,
                EvidenceStatus.REGISTERED,
                null
        );
    }
}