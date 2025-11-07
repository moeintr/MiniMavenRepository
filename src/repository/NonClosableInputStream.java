package repository;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class NonClosableInputStream extends FilterInputStream {
    public NonClosableInputStream(InputStream inputStream) {
        super(inputStream);
    }

    @Override
    public void close() throws IOException { } // ignore close

    public void realClose() throws IOException {
        super.close();
    }
}
