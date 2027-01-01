// Mô phỏng xói mòn cho bản đồ Vaeloria. worldmap.py tự biên dịch bằng gcc và gọi qua ctypes.
#include <math.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
typedef struct { float h; int i; } Node;
static Node *heap; static int hn;
static void push(float h, int i) { int k = hn++; while (k && heap[(k-1)/2].h > h) { heap[k] = heap[(k-1)/2]; k = (k-1)/2; } heap[k] = (Node){h, i}; }
static Node pop(void) {
    Node r = heap[0], l = heap[--hn]; int k = 0;
    for (;;) { int c = 2*k+1; if (c >= hn) break; if (c+1 < hn && heap[c+1].h < heap[c].h) c++; if (heap[c].h >= l.h) break; heap[k] = heap[c]; k = c; }
    heap[k] = l; return r;
}
static const int DX[8] = {-1, 0, 1, -1, 1, -1, 0, 1}, DY[8] = {-1, -1, -1, 0, 0, 1, 1, 1};
/* Dòng chảy khắc đất (stream power, nghiệm ẩn): h nâng dần theo up, nước gom về rồi cắt xuống. fixed: ô giữ nguyên độ cao. */
void fluvial(float *h, const float *up, const float *kf, const uint8_t *fixed, const float *talus, float *area, int n, float dx, int iters, float dt, float diff) {
    int N = n*n; heap = malloc(sizeof(Node)*(N+8)); int *rec = malloc(4*N), *ord = malloc(4*N); uint8_t *seen = malloc(N); float *t = malloc(4*N);
    for (int it = 0; it < iters; it++) {
        memset(seen, 0, N); hn = 0; int on = 0;
        for (int i = 0; i < N; i++) if (fixed[i]) { rec[i] = i; seen[i] = 1; push(h[i], i); } else h[i] += up[i]*dt;
        while (hn) {        // lấp trũng và tìm hướng chảy cùng lúc
            Node c = pop(); ord[on++] = c.i; int y = c.i/n, x = c.i%n;
            for (int k = 0; k < 8; k++) { int a = x+DX[k], b = y+DY[k]; if (a < 0 || b < 0 || a >= n || b >= n) continue; int j = b*n+a; if (seen[j]) continue; seen[j] = 1; rec[j] = c.i; float e = c.h+1e-3f; t[j] = h[j] > e ? h[j] : e; push(t[j], j); }
        }
        for (int i = 0; i < N; i++) { if (!fixed[i]) h[i] = t[i]; area[i] = dx*dx; }
        for (int q = 0; q < on; q++) {   // dốc nhất trong 8 hướng
            int i = ord[q]; if (fixed[i]) continue; int y = i/n, x = i%n; float best = 0; int r = rec[i];
            for (int k = 0; k < 8; k++) { int a = x+DX[k], b = y+DY[k]; if (a < 0 || b < 0 || a >= n || b >= n) continue; int j = b*n+a; float s = (h[i]-h[j])/((k == 0 || k == 2 || k == 5 || k == 7) ? 1.41421f : 1.f); if (s > best) { best = s; r = j; } }
            rec[i] = r;
        }
        for (int q = on-1; q >= 0; q--) { int i = ord[q]; if (rec[i] != i) area[rec[i]] += area[i]; }
        for (int q = 0; q < on; q++) {
            int i = ord[q], r = rec[i]; if (r == i) continue; float d = dx*((i%n != r%n && i/n != r/n) ? 1.41421f : 1.f);
            float f = kf[i]*dt*powf(area[i], .45f)/d; float v = (h[i]+f*h[r])/(1+f), lim = h[r]+talus[i]*d; h[i] = v < lim ? v : lim;
        }
        for (int p = 0; p < 2; p++) {
            memcpy(t, h, 4*N);
            for (int y = 1; y < n-1; y++) for (int x = 1; x < n-1; x++) { int i = y*n+x; if (!fixed[i]) h[i] = t[i]+diff*(t[i-1]+t[i+1]+t[i-n]+t[i+n]-4*t[i]); }
        }
    }
    free(heap); free(rec); free(ord); free(seen); free(t);
}
static uint64_t rs; static float rnd(void) { rs ^= rs << 13; rs ^= rs >> 7; rs ^= rs << 17; return (rs >> 40)/16777216.f; }
/* Giọt nước: khe rãnh nhỏ và nón bồi tích. soft 0..1 là độ mềm của đất, 0 thì không đụng vào. */
void droplets(float *h, const float *soft, int n, int count, uint64_t seed, float erode, float cap_k) {
    rs = seed*0x9E3779B97F4A7C15ull+1; const int R = 2; float w[25], s = 0; int bn = 0, bo[25];
    for (int y = -R; y <= R; y++) for (int x = -R; x <= R; x++) { float d = R+.5f-sqrtf(x*x+y*y); if (d > 0) { w[bn] = d; bo[bn++] = y*n+x; s += d; } }
    for (int i = 0; i < bn; i++) w[i] /= s;
    for (int c = 0; c < count; c++) {
        float x = 4+rnd()*(n-9), y = 4+rnd()*(n-9), dx = 0, dy = 0, v = 1, water = 1, sed = 0;
        for (int l = 0; l < 64; l++) {
            int ix = x, iy = y, i = iy*n+ix; float u = x-ix, q = y-iy; if (soft[i] <= 0) break;
            float a = h[i], b = h[i+1], e = h[i+n], f = h[i+n+1], h0 = a*(1-u)*(1-q)+b*u*(1-q)+e*(1-u)*q+f*u*q;
            float gx = (b-a)*(1-q)+(f-e)*q, gy = (e-a)*(1-u)+(f-b)*u; dx = dx*.12f-gx*.88f; dy = dy*.12f-gy*.88f; float L = sqrtf(dx*dx+dy*dy); if (L < 1e-5f) break;
            dx /= L; dy /= L; x += dx; y += dy; if (x < 4 || y < 4 || x > n-5 || y > n-5) break;
            int jx = x, jy = y, j = jy*n+jx; float u2 = x-jx, q2 = y-jy, h1 = h[j]*(1-u2)*(1-q2)+h[j+1]*u2*(1-q2)+h[j+n]*(1-u2)*q2+h[j+n+1]*u2*q2, dh = h1-h0;
            float cap = fmaxf(-dh, .02f)*v*water*cap_k;
            if (sed > cap || dh > 0) { float dep = dh > 0 ? fminf(dh, sed) : (sed-cap)*.3f; sed -= dep; h[i] += dep*(1-u)*(1-q); h[i+1] += dep*u*(1-q); h[i+n] += dep*(1-u)*q; h[i+n+1] += dep*u*q; }
            else { float er = fminf((cap-sed)*erode*soft[i], -dh); for (int k = 0; k < bn; k++) h[i+bo[k]] -= er*w[k]*(soft[i+bo[k]] > 0); sed += er; }
            v = sqrtf(fmaxf(0, v*v-dh*2)); water *= .982f;
        }
    }
}
/* Đất đá trượt xuống khi dốc quá góc nghỉ. */
void slump(float *h, const float *talus, const uint8_t *fixed, int n, int iters) {
    for (int it = 0; it < iters; it++) for (int y = 1; y < n-1; y++) for (int x = 1; x < n-1; x++) {
        int i = y*n+x, bj = -1; float m = 0; for (int k = 0; k < 8; k++) { int j = i+DY[k]*n+DX[k]; float d = h[i]-h[j]-talus[i]*((DX[k] && DY[k]) ? 1.414f : 1.f); if (d > m) { m = d; bj = j; } }
        if (bj >= 0) { float mv = m*.4f; if (!fixed[i]) h[i] -= mv; if (!fixed[bj]) h[bj] += mv; }
    }
}
