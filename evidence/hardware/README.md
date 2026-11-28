# Hardware evidence
The original [STL designs, ring distribution and assembly/firmware specification](../../smartkc/hardware/README.md) are already in the repository. [CAD dimensions](cad-dimensions.json) contain extents calculated from those repository STLs with SHA-256 identifiers.

STL files do not encode physical units. Values follow the upstream millimetre design convention and are **CAD extents, not measured dimensions of the printed attachment**. On 28 November 2026, the user confirmed that the printed parts use these same designs at **100% (1:1) scale**. The listed STL extents therefore describe their nominal dimensions; actual print tolerances have not been measured.

The upstream design specifies a 12-pixel WS2812/WS2812B LED ring, ATtiny85/Digispark board, USB OTG supply and printed head/base/diffuser. This is a design specification; fitted components and material must still be checked against the actual assembly. Upstream example prices are historical estimates, not current quotations or the user's actual spending. Actual spending is now recorded separately below; the user-supplied component-table screenshot identifies the fitted models below.

[Four real-life prototype photographs](photos/README.md) now document the illuminated ring interior, phone/attachment connection, LED/controller wiring and separate printed components. They do not demonstrate a permanent calibrated camera mount. Next evidence: physical ruler/caliper measurements and measured camera/attachment distance if available.

## Reported prototype cost

The user supplied these amounts on 28 November 2026. They document reported spending; receipts were not supplied.

| Item | Cost (INR) |
|---|---:|
| 3D printing, combined printed parts | 4,844 |
| ATtiny85 USB board and OTG cable, combined | 483 |
| Ring LED | 250 |
| Insulated wires | 65 |
| Break wires (user wording) | 12 |
| **Total supplied prototype costs** | **5,654** |

[Cost table](cost-entry.csv) and [structured record](reported-costs.json). Printing and board/OTG amounts remain grouped because individual prices were not supplied. The phone is excluded from this total. The component-table screenshot supplied by the user identifies a **WS2812B 12-bit RGB circular ring (12 LEDs)** and an **ATtiny85 Digispark USB development board**. This records supplied component specifications, not measured electrical characteristics. Physical dimensions remain unmeasured. Material specifications from the newly supplied table are recorded below.

## Supplied part geometry and material specifications

The user supplied a table headed “Measured part geometry” on 28 November 2026. Its stated method is **official STL mesh volume and bounding box**, so these are design-file measurements rather than measurements of the printed prototype.

| Part | Rounded design bounding box | Reported solid volume | Specified material | Estimated mass |
|---|---|---:|---|---:|
| Placido head | Diameter 70 x 79 mm | 32.2 cm³ | PA12 | approximately 32.5 g |
| Placido base | 75 x 114 x 19 mm | 19.6 cm³ | PA12 | approximately 19.8 g |
| Diffuser | Diameter 34 x 69 mm | 4.2 cm³ | PLA | approximately 4.3 g |

The rounded dimensions agree with the repository STL extents within 0.5 mm on each axis. Volumes are transcribed from the supplied table. Weights are estimates, not scale readings. The table states a PA12 density of 1.01 g/cm³. Actual printed dimensions, mass, infill and material verification are not supplied. See the [structured part specifications](reported-part-specifications.json).

Fabrication confirmation: the user reports that all three parts were printed from the same designs at **100% scale**. This confirms the intended nominal geometry. It does not mean 100% infill, measured zero dimensional error, or a calibrated camera-to-eye distance.
