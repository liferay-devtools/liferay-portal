## YMLRESTCreatorSchemaCheck

REST APIs reference the `Creator` schema of headless-delivery in
`rest-openapi.yaml` instead of declaring their own copy or referencing the copy
of another API. Copies drift in which fields they fill, so every API returns the
same creator JSON only when they share one schema. See LPD-120191.

### Example

```yaml
components:
    schemas:
        Country:
            properties:
                creator:
                    $ref: ../../headless-delivery/headless-delivery-impl/rest-openapi.yaml#Creator
                    description:
                        The user who created the country.
                    readOnly: true
```

Instead of

```yaml
components:
    schemas:
        Country:
            properties:
                creator:
                    $ref: "#/components/schemas/Creator"
                    description:
                        The user who created the country.
                    readOnly: true
        Creator:
            properties:
                ...
```