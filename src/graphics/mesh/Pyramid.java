package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Pyramid extends Solid{
    public Pyramid() {
        super(new VertexBuffer(
                        new Point3D( 0,  0,  1), // 0: top
                        new Point3D( 0.5, -0.5,  0), // 1: Base
                        new Point3D( 0.5,  0.5,  0), // 2: Base
                        new Point3D(-0.5,  0.5,  0), // 3: Base
                        new Point3D(-0.5, -0.5,  0)  // 4: Base
                ),
                new IndexBuffer(
                        // base to top
                        1,0,
                        2,0,
                        3,0,
                        4,0,
                        //base connection
                        1,2,
                        2,3,
                        3,4,
                        4,1
                )
        );
    }
}
