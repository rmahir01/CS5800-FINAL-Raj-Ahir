//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.pattern;

import java.io.IOException;
import java.nio.file.Path;

public interface HashingStrategy {

    String calculateHash(Path filePath) throws IOException;
}