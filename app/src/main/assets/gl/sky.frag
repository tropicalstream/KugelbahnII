uniform bool pixelWorld;
in vec2 uv;
out vec4 color;
void main() {
    vec2 q=(uv-.5)*vec2(1.33,1.);
    vec3 ray=normalize(-backV*zoom*.5+rightV*q.x+upV*q.y);
    float h=1.-smoothstep(.0,.79,length(q-vec2(.04,.05)));
    float f=pow(max(0.,1.-abs(ray.y+.10)),6.);
    vec3 c=sky*(.135*h+.075*f+.019)+vec3(.011,.016,.032)*h;
    float u=dot(ray,vec3(.94,.36,.1))+.03*sin(clockTime*.16);
    float rayBand=pow(.5+.5*cos(u*26.+2.*sin(u*5.)),6.);
    c+=sky*(.032+.054*rayBand)*smoothstep(-.48,.32,ray.y)*h;
    c+=accent*.02*h*h;
    if(pixelWorld) {
        // Fixed, very faint vector horizon. No full-screen flashes or camera-locked scan lines.
        float y=max(.041,-ray.y);
        vec2 grid=ray.xz*(3.2/y);
        vec2 lines=abs(fract(grid)-.5)/max(fwidth(grid),vec2(.0001));
        float v=1.-smoothstep(.08,.85,min(lines.x,lines.y));
        float fade=smoothstep(.08,.35,-ray.y)*max(.0,1.+ray.y);
        c+=vec3(.097,.061,.24)*v*fade+vec3(.11,.009,.08)*pow(max(.0,1.-abs(ray.y+.07)),13.);
    }
    color=vec4(c,1.);
}
