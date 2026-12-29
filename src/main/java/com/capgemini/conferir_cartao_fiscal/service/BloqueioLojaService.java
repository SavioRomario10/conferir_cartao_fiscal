package com.capgemini.conferir_cartao_fiscal.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

@Service
public class BloqueioLojaService {

    public BloqueioLoja adquirirBloqueio(
            String sigla,
            String pastaDestino) throws IOException {

        if (sigla == null || sigla.isBlank()) {
            throw new IllegalArgumentException(
                    "Sigla da loja não informada.");
        }

        if (pastaDestino == null || pastaDestino.isBlank()) {
            throw new IllegalArgumentException(
                    "Pasta de destino não informada.");
        }

        String siglaNormalizada =
                sigla.trim().toUpperCase(Locale.ROOT);

        if (!siglaNormalizada.matches("[A-Z0-9_-]{1,30}")) {
            throw new IllegalArgumentException(
                    "Sigla inválida para bloqueio: " + sigla);
        }

        Path diretorioBloqueios =
                Path.of(pastaDestino).resolve(".locks");

        Files.createDirectories(diretorioBloqueios);

        Path arquivoBloqueio =
                diretorioBloqueios.resolve(
                        siglaNormalizada + ".lock");

        FileChannel canal =
                FileChannel.open(
                        arquivoBloqueio,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE);

        try {

            FileLock lock;

            try {
                lock = canal.tryLock();

            } catch (OverlappingFileLockException e) {
                lock = null;
            }

            if (lock == null) {

                canal.close();

                throw new IllegalStateException(
                        "A loja " + siglaNormalizada
                                + " já está sendo processada.");
            }

            return new BloqueioLoja(
                    canal,
                    lock);

        } catch (IOException | RuntimeException e) {

            if (canal.isOpen()) {
                canal.close();
            }

            throw e;
        }
    }

    public static final class BloqueioLoja
            implements AutoCloseable {

        private final FileChannel canal;
        private final FileLock lock;

        private BloqueioLoja(
                FileChannel canal,
                FileLock lock) {

            this.canal = canal;
            this.lock = lock;
        }

        @Override
        public void close() throws IOException {

            try {

                if (lock.isValid()) {
                    lock.release();
                }

            } finally {

                canal.close();
            }
        }
    }
}