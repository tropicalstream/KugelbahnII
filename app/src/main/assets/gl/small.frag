in vec2 uv;
uniform sampler2D picture;
out vec4 color;
void main(){
    vec2 t=vec2(1./1280.,1./480.);
    vec3 c=texture(picture,uv+t).rgb+texture(picture,uv-t).rgb+
        texture(picture,uv+vec2(t.x,-t.y)).rgb+texture(picture,uv+vec2(-t.x,t.y)).rgb;
    c*=.25;
    color=vec4(c*smoothstep(.37,.96,max(c.r,max(c.g,c.b))),1.);
}
