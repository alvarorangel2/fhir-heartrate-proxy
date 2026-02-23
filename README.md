# fhir-heartrate-proxy
Sistema proxy en Java para la integración de un sensor de frecuencia cardíaca en un entorno sanitario estandarizado mediante HL7 FHIR R5. Recoge datos de frecuencia cardíaca (instantánea y media), los persiste en MySQL y los mapea a recursos FHIR (Patient, Device, Observation) para enviarlos al servidor HAPI FHIR.
