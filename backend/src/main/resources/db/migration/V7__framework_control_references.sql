CREATE TABLE framework_control_references (
    framework_id VARCHAR(32) NOT NULL,
    edition VARCHAR(32) NOT NULL,
    control_id VARCHAR(24) NOT NULL,
    publisher_url VARCHAR(512) NOT NULL,
    PRIMARY KEY (framework_id, edition, control_id),
    CHECK (framework_id <> '' AND edition <> '' AND control_id <> ''),
    CHECK (publisher_url LIKE 'https://%')
);

INSERT INTO framework_control_references (framework_id, edition, control_id, publisher_url)
VALUES
    ('ISO-27001', '2022', 'A.8.8',
     'https://www.iso.org/standard/27001'),
    ('SOC-2', '2017-TSC-2022-POF', 'CC7.1',
     'https://www.aicpa-cima.com/resources/download/2017-trust-services-criteria-with-revised-points-of-focus-2022'),
    ('PCI-DSS', '4.0.1', '6.3.3',
     'https://www.pcisecuritystandards.org/document_library/?class=pcidss&doc=pci_dss');
