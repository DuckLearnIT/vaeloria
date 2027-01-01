#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in ivec2 UV2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 at;
out vec4 tint;
out vec3 kind;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    at = UV0;
    tint = Color;
    // x: tan tới đâu, y: độ đặc (8 bit thấp) và độ nóng (7 bit cao)
    kind = vec3(float(UV2.x) / 255.0, float(UV2.y & 255) / 255.0, float((UV2.y >> 8) & 127) / 127.0);
}
