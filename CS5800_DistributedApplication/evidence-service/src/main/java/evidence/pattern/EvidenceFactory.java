//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.pattern;

import evidence.model.Evidence;

import java.io.IOException;
import java.nio.file.Path;

public abstract class EvidenceFactory {

    public abstract Evidence createEvidence(
            String fileName,
            String description,
            String filePath
    ) throws IOException;
}