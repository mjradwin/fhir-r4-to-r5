package org.radwin.fhir;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.convertors.factory.VersionConvertorFactory_40_50;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class R4ToR5Converter {

    public static void main(String[] args) throws IOException {
        Path inputDir = args.length > 0
                ? Paths.get(args[0])
                : Paths.get("synthea_sample_data_fhir_latest");
        Path outputDir = args.length > 1
                ? Paths.get(args[1])
                : Paths.get("synthea_sample_data_fhir_r5");

        if (!Files.isDirectory(inputDir)) {
            System.err.println("Input directory not found: " + inputDir);
            System.exit(1);
        }
        Files.createDirectories(outputDir);

        FhirContext r4Ctx = FhirContext.forR4();
        FhirContext r5Ctx = FhirContext.forR5();
        IParser r4Parser = r4Ctx.newJsonParser();
        IParser r5Parser = r5Ctx.newJsonParser().setPrettyPrint(true);

        List<Path> jsonFiles = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(inputDir, "*.json")) {
            stream.forEach(jsonFiles::add);
        }
        jsonFiles.sort(Path::compareTo);

        System.out.println("Found " + jsonFiles.size() + " JSON files in " + inputDir);

        int success = 0;
        int failed = 0;

        for (int i = 0; i < jsonFiles.size(); i++) {
            Path file = jsonFiles.get(i);
            String filename = file.getFileName().toString();
            System.out.printf("[%d/%d] %s ... ", i + 1, jsonFiles.size(), filename);

            try {
                String r4Json = Files.readString(file);
                org.hl7.fhir.r4.model.Resource r4Resource =
                        (org.hl7.fhir.r4.model.Resource) r4Parser.parseResource(r4Json);
                org.hl7.fhir.r5.model.Resource r5Resource =
                        VersionConvertorFactory_40_50.convertResource(r4Resource);
                String r5Json = r5Parser.encodeResourceToString(r5Resource);
                Files.writeString(outputDir.resolve(filename), r5Json);
                System.out.println("OK");
                success++;
            } catch (Exception e) {
                System.out.println("FAILED: " + e.getMessage());
                failed++;
            }
        }

        System.out.println("\nDone. " + success + " converted, " + failed + " failed.");
    }
}
