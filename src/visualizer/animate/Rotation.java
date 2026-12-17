package visualizer.animate;

import java.awt.Component;

import visualizer.edge.Edge;
import visualizer.graph.Graph;
import visualizer.vertex.Vertex;

/**
 * NOTE: The pseudo-3D camera and its rotation logic, lifted out of {@link Graph}. Vertices carry a
 * world (x,y,z); project() applies yaw (spin about Z) and pitch (tilt about X) then a
 * perspective divide, so the whole scene can be rotated by dragging the background. This class
 * owns yaw/pitch plus the camera constants (cx/cy/focal), the projection, the rotation-driven
 * relayout (fit-to-bounds by iterative scaling, then re-project, scale discs by depth, fade far
 * nodes toward the background, record depth for paint-ordering), the depth z-ordering, and the
 * drag-to-rotate. Graph keeps a thin handle and delegates, so callers (mouse drag, demo spin,
 * component resize, add/remove relayout) are unchanged. It operates on a Graph through its
 * public API - the graph owns the UI, this class owns the camera.
 */
public final class Rotation
{
    public double yaw = 0, pitch = 0;
    // NOTE: projection center (canvas center)
    public int cx = 0, cy = 0;
    // NOTE: perspective focal length
    public double focal = 900;

    // NOTE: how much far nodes shrink (1.0 = no shrink, flatter; lower = stronger 3D).
    public static double SIZE_FLOOR = Double.parseDouble(System.getProperty("size.floor", "0.55"));

    private final Graph graph;

    public Rotation(Graph graph)
    {
        this.graph = graph;
        cx = getWidth() / 2;
        cy = getHeight() / 2;
        focal = 900 + Math.min(getWidth(), getHeight());
    }

    private int getWidth()  { return graph.getWidth(); }
    private int getHeight() { return graph.getHeight(); }

    // NOTE: Map a world point (x,y,z) to screen (sx,sy) with a perspective divide.
    // x,y are in the same units as the vertex world coords (panel pixels around the center);
    // z is the pseudo-depth (positive toward the viewer). The returned array is
    // {sx, sy, scale, depth} where scale = focal/(focal+z') (near > 1, far < 1) and
    // depth = focal+z' is used to sort painting (smaller depth = nearer).
    public double[] project(double x, double y, double z)
    {
        double cy_ = Math.cos(yaw),  sy_ = Math.sin(yaw);
        double cp  = Math.cos(pitch), sp = Math.sin(pitch);

        // NOTE: x,y are panel coordinates: rotate about the canvas center so the
        // un-rotated view (yaw=pitch=0) reproduces the original 2D layout.
        double ox = x - cx;
        double oy = y - cy;

        // NOTE: yaw about the Z axis
        double x1 = ox * cy_ - oy * sy_;
        double y1 = ox * sy_ + oy * cy_;
        double z1 = z;

        // NOTE: pitch about the X axis
        double x2 = x1;
        double y2 = y1 * cp - z1 * sp;
        double z2 = y1 * sp + z1 * cp;

        double depth = focal + z2;
        if (depth < 1) depth = 1;
        double s = focal / depth;

        double sx = cx + x2 * s;
        double sy = cy + y2 * s;
        return new double[]{sx, sy, s, z2};
    }

    // NOTE: Pseudo-3D layout.
    // Fit the scene into bounds, then project every node through the camera: place the
    // disc, scale it with depth (near big, far small), fade it with depth (far gray, near
    // full color), and record its depth so painting can draw the far side first. Edges
    // and their labels follow the endpoints.
    public void relayout3D()
    {
        int gw = getWidth(), gh = getHeight();
        cx = gw / 2;
        cy = gh / 2;
        focal = 900 + Math.min(gw, gh);
        if (graph.vertices.isEmpty()) { graph.repaint(); return; }

        // NOTE: Pass 1: project the RAW world coords at the current yaw/pitch and stash each
        // node's center (sx0,sy0), its projected scale (sc0) and its depth (dp0). These
        // are the *rotated* positions - the node's own (x,y) is only its pre-rotation
        // layout slot, so rotating must move nodes in screen space, not just resize them.
        int n = graph.vertices.size();
        double[] sx0 = new double[n], sy0 = new double[n], sc0 = new double[n], dp0 = new double[n];
        double minSx = Double.MAX_VALUE, maxSx = -Double.MAX_VALUE;
        double minSy = Double.MAX_VALUE, maxSy = -Double.MAX_VALUE;
        double minScale = Double.MAX_VALUE, maxScale = -Double.MAX_VALUE;
        double minDepth = Double.MAX_VALUE, maxDepth = -Double.MAX_VALUE;
        int idx = 0;
        for (Vertex v : graph.vertices)
        {
            double[] p = project(v.x, v.y, v.z);
            sx0[idx] = p[0]; sy0[idx] = p[1]; sc0[idx] = p[2]; dp0[idx] = p[3];
            minSx = Math.min(minSx, p[0]); maxSx = Math.max(maxSx, p[0]);
            minSy = Math.min(minSy, p[1]); maxSy = Math.max(maxSy, p[1]);
            minScale = Math.min(minScale, p[2]); maxScale = Math.max(maxScale, p[2]);
            minDepth = Math.min(minDepth, p[3]); maxDepth = Math.max(maxDepth, p[3]);
            idx++;
        }

        double availW = Math.max(1, gw - 2 * 60);
        double availH = Math.max(1, gh - 2 * 60);
        double spanX = Math.max(1, maxSx - minSx);
        double spanY = Math.max(1, maxSy - minSy);

        // NOTE: The projected scale sc = focal/(focal+z') varies from minScale (far) to
        // maxScale (near). The drawn disc is sc0*ks, so the far nodes shrink toward
        // SIZE_FLOOR of their normal drawn size (nearest keep sc=1). To make the FARTHEST
        // disc land at SIZE_FLOOR*D and the NEAREST at 1*D, ks must equal
        // SIZE_FLOOR/minScale (then nearest sc0*ks = maxScale*SIZE_FLOOR/minScale ~ 1).
        double ks = SIZE_FLOOR / Math.max(0.01, minScale);

        // NOTE: fit the rotated bounding box (scaled by ks) into the viewport, with margin
        double fit = Math.min(availW / (spanX * ks), availH / (spanY * ks));
        fit = Math.clamp(fit, 0.0001, 3.0);
        ks *= fit;

        // NOTE: keep the center fixed so the whole scene stays put while it rotates.
        double bcx = cx, bcy = cy;

        // NOTE: Pass 2: place each node at its ROTATED, fitted position, then scale/fade by depth.
        idx = 0;
        for (Vertex v : graph.vertices)
        {
            double depthNorm = (dp0[idx] - minDepth) / Math.max(1e-3, maxDepth - minDepth);
            v.sx = (int) (cx + (sx0[idx] - bcx) * ks);
            v.sy = (int) (cy + (sy0[idx] - bcy) * ks);
            v.depth = dp0[idx];
            v.depthFade = 1.0 - depthNorm;   // 1 = near, 0 = far
            v.scale = sc0[idx] * ks * (SIZE_FLOOR + (1.0 - SIZE_FLOOR) * v.depthFade);
            int d = Math.max(16, (int) (Vertex.D * v.scale));
            v.setBounds(v.sx - d / 2, v.sy - d / 2, d, d);
            v.revalidate();
            v.repaint();
            idx++;
        }
        for (Edge e : graph.edges)
        {
            e.handleCoordinates();
            if (e.label != null)
            {
                int lx = (e.v1.sx + e.v2.sx) / 2;
                int ly = (e.v1.sy + e.v2.sy) / 2;
                e.label.setBounds(lx - 10, ly - 10, 20, 20);
                e.label.revalidate();
                e.label.repaint();
            }
        }
        applyZOrder();
        graph.repaint();
    }

    public void applyZOrder()
    {
        Component[] comps = graph.getComponents();
        // NOTE: Swing z-order index 0 is the FRONTMOST (painted last, gets mouse first),
        // so sort DESCENDING by zRank: nearest node -> index 0, farthest node ->
        // higher, edges/labels (lowest zRank) -> the back.
        java.util.Arrays.sort(comps, java.util.Comparator.comparingDouble(this::zRank).reversed());
        for (int i = 0; i < comps.length; i++)
            graph.setComponentZOrder(comps[i], i);
    }

    private double zRank(Component c)
    {
        if (c instanceof Vertex) return 1000.0 - ((Vertex) c).depth;
        if (c instanceof Edge)
        {
            Edge e = (Edge) c;
            double mid = ((e.v1 != null ? e.v1.depth : 0) + (e.v2 != null ? e.v2.depth : 0)) / 2.0;
            return -mid;
        }
        return 500.0;
    }

    // NOTE: Rotate the camera by a drag delta (pixels).
    public void rotate(int dx, int dy)
    {
        yaw  += dx * 0.01;
        pitch += dy * 0.01;
        if (pitch >  Math.PI / 2) pitch =  Math.PI / 2;
        if (pitch < -Math.PI / 2) pitch = -Math.PI / 2;
        relayout3D();
    }

    // NOTE: Reset the camera to the front view.
    public void reset()
    {
        yaw = 0; pitch = 0;
        relayout3D();
    }
}
