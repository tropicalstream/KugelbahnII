layout(location=0) in vec4 position;
layout(location=1) in vec4 tint;
out vec4 light;
void main(){
    gl_Position=camera(position.xyz);
    gl_PointSize=clamp(position.w*zoom*240./max(.3,gl_Position.w),1.,80.);
    light=tint;
}
