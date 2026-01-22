import java.io.FilterReader;
import java.io.FilterWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

public class ShiftCipherFilters {

    public static class ShiftFilterReader extends FilterReader {
        private final int key;

        public ShiftFilterReader(Reader in, char keyChar) {
            super(in);
            this.key = keyChar;
        }

        @Override
        public int read() throws IOException {
            int c = super.read();
            if (c == -1) return -1;
            return (char) (c + key);
        }

        @Override
        public int read(char[] cbuf, int off, int len) throws IOException {
            int n = super.read(cbuf, off, len);
            if (n <= 0) return n;
            for (int i = off; i < off + n; i++) {
                cbuf[i] = (char) (cbuf[i] + key);
            }
            return n;
        }
    }

    public static class UnshiftFilterReader extends FilterReader {
        private final int key;

        public UnshiftFilterReader(Reader in, char keyChar) {
            super(in);
            this.key = keyChar;
        }

        @Override
        public int read() throws IOException {
            int c = super.read();
            if (c == -1) return -1;
            return (char) (c - key);
        }

        @Override
        public int read(char[] cbuf, int off, int len) throws IOException {
            int n = super.read(cbuf, off, len);
            if (n <= 0) return n;
            for (int i = off; i < off + n; i++) {
                cbuf[i] = (char) (cbuf[i] - key);
            }
            return n;
        }
    }

    public static class ShiftFilterWriter extends FilterWriter {
        private final int key;

        public ShiftFilterWriter(Writer out, char keyChar) {
            super(out);
            this.key = keyChar;
        }

        @Override
        public void write(int c) throws IOException {
            super.write((char) (c + key));
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            char[] tmp = new char[len];
            for (int i = 0; i < len; i++) {
                tmp[i] = (char) (cbuf[off + i] + key);
            }
            super.write(tmp, 0, len);
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            String sub = str.substring(off, off + len);
            char[] chars = sub.toCharArray();
            for (int i = 0; i < chars.length; i++) {
                chars[i] = (char) (chars[i] + key);
            }
            super.write(chars, 0, chars.length);
        }
    }
}
