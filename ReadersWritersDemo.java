public class ReadersWritersDemo {

    /**
     * Monitor para lectores-escritores con PREFERENCIA A ESCRITORES.
     */
    static class ReadWriteMonitor {
        private int readers = 0;        // lectores activos
        private int writers = 0;        // escritores activos (0 o 1)
        private int writeRequests = 0;  // escritores en espera

        // Llamar antes de leer
        public synchronized void startRead() throws InterruptedException {
            // Si hay escritor activo o hay escritores esperando, espera.
            while (writers > 0 || writeRequests > 0) {
                wait();
            }
            readers++;
        }

        // Llamar al terminar de leer
        public synchronized void endRead() {
            readers--;
            // Notificar a todos porque puede haber escritores esperando o lectores nuevos.
            notifyAll();
        }

        // Llamar antes de escribir
        public synchronized void startWrite() throws InterruptedException {
            writeRequests++;
            // Esperar hasta que no haya lectores ni escritores activos
            while (readers > 0 || writers > 0) {
                wait();
            }
            writeRequests--;
            writers++;
        }

        // Llamar al terminar de escribir
        public synchronized void endWrite() {
            writers--;
            // Notificar a todos (lectores y escritores en espera)
            notifyAll();
        }
    }

    /**
     * Recurso compartido simple: un entero.
     * Lecturas y escrituras usan el monitor.
     */
    static class SharedResource {
        private int value = 0;
        private final ReadWriteMonitor monitor;

        public SharedResource(ReadWriteMonitor monitor) {
            this.monitor = monitor;
        }

        public int read(String readerName) throws InterruptedException {
            monitor.startRead();
            try {
                // Simular trabajo de lectura corto
                Thread.sleep(50);
                System.out.printf("[%s] leyo: %d%n", readerName, value);
                return value;
            } finally {
                monitor.endRead();
            }
        }

        public void write(int newValue, String writerName) throws InterruptedException {
            monitor.startWrite();
            try {
                // Simular trabajo de escritura
                Thread.sleep(100);
                value = newValue;
                System.out.printf("[%s] escribio: %d%n", writerName, value);
            } finally {
                monitor.endWrite();
            }
        }
    }

    // Hilo lector
    static class Reader extends Thread {
        private final SharedResource resource;
        private final int iterations;

        public Reader(String name, SharedResource resource, int iterations) {
            super(name);
            this.resource = resource;
            this.iterations = iterations;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < iterations; i++) {
                    // Espera aleatoria para simular concurrencia
                    Thread.sleep((long) (Math.random() * 200));
                    resource.read(getName());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Hilo escritor
    static class Writer extends Thread {
        private final SharedResource resource;
        private final int iterations;

        public Writer(String name, SharedResource resource, int iterations) {
            super(name);
            this.resource = resource;
            this.iterations = iterations;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < iterations; i++) {
                    Thread.sleep((long) (Math.random() * 400));
                    int newValue = (int) (Math.random() * 1000);
                    resource.write(newValue, getName());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    //  crea lectores y escritores y los lanza
    public static void main(String[] args) throws InterruptedException {
        ReadWriteMonitor monitor = new ReadWriteMonitor();
        SharedResource resource = new SharedResource(monitor);

        // Parámetros: ajusta cantidad de hilos y repeticiones
        int numReaders = 5;
        int numWriters = 2;
        int readerIterations = 8;
        int writerIterations = 5;

        Thread[] readers = new Thread[numReaders];
        Thread[] writers = new Thread[numWriters];

        for (int i = 0; i < numReaders; i++) {
            readers[i] = new Reader("Lector-" + (i + 1), resource, readerIterations);
        }
        for (int i = 0; i < numWriters; i++) {
            writers[i] = new Writer("Escritor-" + (i + 1), resource, writerIterations);
        }

        // Iniciar todos
        for (Thread w : writers) w.start();
        for (Thread r : readers) r.start();

        // Esperar a que terminen
        for (Thread w : writers) w.join();
        for (Thread r : readers) r.join();

        System.out.println("Ejecucion finalizada.");
    }
}
