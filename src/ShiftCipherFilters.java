import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FilterReader;
import java.io.FilterWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

public final class ShiftCipherFilters {

    private static final Logger log = LogManager.getLogger("cipher");
    private ShiftCipherFilters() {}

    public static final class ShiftFilterWriter extends FilterWriter {
        private final int shift;

        public ShiftFilterWriter(Writer out, char key) {
            super(out);
            this.shift = key;
        }

        @Override
        public void write(int c) throws IOException {
            super.write(c + shift);
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            char[] tmp = new char[len];
            for (int i = 0; i < len; i++) {
                tmp[i] = (char) (cbuf[off + i] + shift);
            }
            super.write(tmp, 0, len);
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            char[] buf = str.substring(off, off + len).toCharArray();
            for (int i = 0; i < buf.length; i++) {
                buf[i] = (char) (buf[i] + shift);
            }
            super.write(buf, 0, buf.length);
        }
    }

    public static final class UnshiftFilterReader extends FilterReader {
        private final int shift;

        public UnshiftFilterReader(Reader in, char key) {
            super(in);
            this.shift = key;
        }

        @Override
        public int read() throws IOException {
            int c = super.read();
            return (c == -1) ? -1 : (c - shift);
        }

        @Override
        public int read(char[] cbuf, int off, int len) throws IOException {
            int n = super.read(cbuf, off, len);
            if (n == -1) return -1;
            for (int i = 0; i < n; i++) {
                cbuf[off + i] = (char) (cbuf[off + i] - shift);
            }
            return n;
        }
    }
}
