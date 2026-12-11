package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Cone extends Solid{



    public Cone() {
        super(
                new VertexBuffer(
                        new Point3D( 0,  0,  0.65), // 0: top
                        new Point3D( 0.50,  0,  0), // 1: Base
                        new Point3D( 0.40, -0.29,  0), // 2: Base
                        new Point3D( 0.15, -0.47,  0), // 3: Base
                        new Point3D(-0.15, -0.47,  0), // 4: Base
                        new Point3D(-0.40, -0.29,  0), // 5: Base
                        new Point3D(-0.50,  0,  0.), // 6: Base 5
                        new Point3D(-0.40,  0.29,  0), // 7: Base 6
                        new Point3D(-0.15,  0.47,  0), // 8: Base 7
                        new Point3D( 0.15,  0.47,  0), // 9: Base 8
                        new Point3D( 0.40,  0.29,  0)  // 10: Base 9

        ),new IndexBuffer(
                        // base to top... there is joke there
                0,1,
                        0,2,
                        0,3,
                        0,4,
                        0,5,
                        0,6,
                        0,7,
                        0,8,
                        0,9,
                        0,10,
                        // Base connection
                        1,2,
                        2,3,
                        3,4,
                        4,5,
                        5,6,
                        6,7,
                        7,8,
                        8,9,
                        9,10,
                        10,1



                )
        );
    }
}
