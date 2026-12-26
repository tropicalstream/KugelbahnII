// The texture fields repeat seamlessly. These functions are included only in the
// planetarium's two programs so the other tracks retain the original fragment cost.
uniform sampler2D fieldMap;
vec2 sphereUV(vec3 n) {
    return vec2(.5+atan(n.x,n.z)*.15915494,.5-asin(clamp(n.y,-1.,1.))*.31830989);
}
vec2 field(vec2 p){return textureLod(fieldMap,p,0.).rg;}
float atmosphere(float nv){float a=1.-clamp(nv,0.,1.);return a*a*a;}
