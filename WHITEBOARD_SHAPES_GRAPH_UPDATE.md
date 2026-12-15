# Whiteboard drawing tools update

Added client-side rectangle, ellipse/circle, line, arrow and triangle tools, a toggleable grid, and graph presets (x, x^2, 2x+1, sin(x), cos(x), sqrt(x)). Shapes and graph point data are serialized with the existing board JSON and restored by polling. Existing API routes and participant checks are unchanged.

Limitations: graphing currently offers a safe preset list rather than arbitrary expression parsing; grid visibility is a local display aid. This update does not add WebSocket transport or native Android canvas rendering. Multi-page PDF export and a full symbolic equation editor remain separate work. Test in both tutor and student sessions before production use.
