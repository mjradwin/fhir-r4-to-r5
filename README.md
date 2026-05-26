# fhir-r4-to-r5

Batch-converts FHIR R4 Bundle JSON files to FHIR R5 using
[HAPI FHIR](https://hapifhir.io/)'s built-in
`VersionConvertorFactory_40_50`.

## Prerequisites

- Java 17+
- Maven 3.8+

## Getting sample data

Download **"100 Sample Synthetic Patient Records, FHIR R4"** (36 MB zip)
from the [Synthea Downloads](https://synthea.mitre.org/downloads) page.

Unzip it into this project directory:

```sh
unzip synthea_sample_data_fhir_latest.zip -d synthea_sample_data_fhir_latest
```

You should end up with a `synthea_sample_data_fhir_latest/` directory
containing 108 JSON files.

## Build

```sh
mvn package
```

This produces an executable fat JAR at `target/fhir-r4-to-r5-1.0.jar`.

## Run

```sh
java -jar target/fhir-r4-to-r5-1.0.jar
```

By default, this reads from `synthea_sample_data_fhir_latest/` and writes
R5 output to `synthea_sample_data_fhir_r5/`.

You can specify custom input and output directories:

```sh
java -jar target/fhir-r4-to-r5-1.0.jar /path/to/r4/input /path/to/r5/output
```

## License

BSD 2-Clause. See [LICENSE](LICENSE).
