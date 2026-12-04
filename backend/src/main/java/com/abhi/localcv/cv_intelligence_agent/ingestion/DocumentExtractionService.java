package com.abhi.localcv.cv_intelligence_agent.ingestion;

import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Service
public class DocumentExtractionService {

    private static final int MAX_EXTRACTED_CHARACTERS = 1_000_000;

    public String extractText(byte[] fileContent) {

        AutoDetectParser parser = new AutoDetectParser();

        BodyContentHandler handler =
                new BodyContentHandler(MAX_EXTRACTED_CHARACTERS);

        Metadata metadata = new Metadata();
        ParseContext context = new ParseContext();

        try (ByteArrayInputStream input =
                     new ByteArrayInputStream(fileContent)) {

            parser.parse(input, handler, metadata, context);

            String extractedText = handler.toString().trim();

            if (extractedText.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No readable text found in the document."
                );
            }

            return extractedText;

        } catch (IOException | SAXException | TikaException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to extract text from the uploaded document.",
                    exception
            );
        }
    }
}
