layout(location=0) in vec3 pos;
layout(location=1) in vec3 normal;
layout(location=2) in vec4 material;
layout(location=3) in float part;
layout(std140) uniform Poses { mat4 model[160]; };
out vec3 world, norm, objectN;
flat out vec4 finish;
uniform bool casting;
void main() {
    mat4 m=model[int(part+.25)];
    world=(m*vec4(pos,1.)).xyz;
    norm=mat3(m)*normal;
    objectN=normal;
    finish=material;
    gl_Position=casting ? vec4(sunCoord(world),1.) : camera(world);
}
