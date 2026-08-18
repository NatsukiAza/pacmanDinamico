package com.circostudio.pacman.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.BoxShapeBuilder;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.circostudio.pacman.entity.Direction;
import com.circostudio.pacman.entity.Ghost;
import com.circostudio.pacman.entity.GhostState;
import com.circostudio.pacman.maze.Maze;
import com.circostudio.pacman.maze.TileType;
import com.circostudio.pacman.sim.GameSession;

public final class MazeRenderer {
    private static final float WALL_H = 0.72f;
    private static final long USAGE = VertexAttributes.Usage.Position
            | VertexAttributes.Usage.Normal
            | VertexAttributes.Usage.TextureCoordinates;

    private final PerspectiveCamera camera = new PerspectiveCamera(34f, 1, 1);
    private final ModelBatch batch = new ModelBatch();
    private final Environment environment = new Environment();
    private final ModelBuilder builder = new ModelBuilder();
    private final Matrix4 boxTransform = new Matrix4();
    private final Vector3 lookAt = new Vector3();
    private final Color tint = new Color();

    private final Texture brickTexture;
    private final Material wallMat;
    private final Material floorMat;
    private final Material houseMat;
    private final Material gateMat;
    private final Material pelletMat;
    private final Material powerMat;
    private final Model pacModel;
    private final Model ghostModel;
    private final ModelInstance pacInstance;
    private final ModelInstance[] ghostInstances = new ModelInstance[4];

    private Model staticModel;
    private ModelInstance staticInstance;
    private Model pelletModel;
    private ModelInstance pelletInstance;
    private Maze maze;
    private int bakedPellets = -1;
    private float pulse;

    public MazeRenderer() {
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.45f, 0.46f, 0.52f, 1f));
        environment.add(new DirectionalLight().set(0.9f, 0.88f, 0.8f, -0.2f, -1f, -0.15f));
        brickTexture = bricks();
        wallMat = new Material(
                TextureAttribute.createDiffuse(brickTexture),
                ColorAttribute.createDiffuse(0.4f, 0.6f, 1f, 1f));
        floorMat = new Material(ColorAttribute.createDiffuse(0.04f, 0.05f, 0.1f, 1f));
        houseMat = new Material(ColorAttribute.createDiffuse(0.14f, 0.16f, 0.3f, 1f));
        gateMat = new Material(ColorAttribute.createDiffuse(0.95f, 0.55f, 0.85f, 1f));
        pelletMat = new Material(ColorAttribute.createDiffuse(1f, 0.92f, 0.45f, 1f));
        powerMat = new Material(
                ColorAttribute.createDiffuse(0.45f, 0.85f, 1f, 1f),
                ColorAttribute.createEmissive(0.1f, 0.25f, 0.4f, 1f));
        Material pacMat = new Material(
                ColorAttribute.createDiffuse(1f, 0.92f, 0.12f, 1f),
                ColorAttribute.createEmissive(0.55f, 0.4f, 0.02f, 1f));
        Material ghostMat = new Material(ColorAttribute.createDiffuse(Color.WHITE));

        pacModel = builder.createSphere(0.78f, 0.78f, 0.78f, 14, 10, pacMat, USAGE);
        ghostModel = builder.createCapsule(0.32f, 0.72f, 8, ghostMat, USAGE);
        pacInstance = new ModelInstance(pacModel);
        for (int i = 0; i < ghostInstances.length; i++) {
            ghostInstances[i] = new ModelInstance(ghostModel);
        }
    }

    public PerspectiveCamera camera() {
        return camera;
    }

    public void resize(int width, int height) {
        camera.viewportWidth = Math.max(1, width);
        camera.viewportHeight = Math.max(1, height);
        if (maze != null) {
            frameMaze();
        } else {
            camera.update();
        }
    }

    public void bind(Maze maze) {
        this.maze = maze;
        if (staticModel != null) {
            staticModel.dispose();
        }
        float w = maze.width();
        float h = maze.height();
        builder.begin();
        com.badlogic.gdx.graphics.g3d.model.Node floor = builder.node();
        floor.translation.set(w / 2f - 0.5f, -0.06f, h / 2f - 0.5f);
        MeshPartBuilder part = builder.part("floor", GL20.GL_TRIANGLES, USAGE, floorMat);
        BoxShapeBuilder.build(part, w + 1.6f, 0.1f, h + 1.6f);

        builder.node();
        part = builder.part("walls", GL20.GL_TRIANGLES, USAGE, wallMat);
        appendTiles(part, maze, TileType.WALL, WALL_H / 2f, 0.98f, WALL_H, 0.98f);

        builder.node();
        part = builder.part("house", GL20.GL_TRIANGLES, USAGE, houseMat);
        appendTiles(part, maze, TileType.HOUSE, 0.07f, 0.92f, 0.14f, 0.92f);

        builder.node();
        part = builder.part("gate", GL20.GL_TRIANGLES, USAGE, gateMat);
        appendTiles(part, maze, TileType.GATE, 0.16f, 0.9f, 0.32f, 0.22f);

        staticModel = builder.end();
        staticInstance = new ModelInstance(staticModel);
        bakedPellets = -1;
        bakePellets();
        frameMaze();
    }

    public void render(GameSession session, float dt) {
        if (maze != session.maze()) {
            bind(session.maze());
        }
        if (bakedPellets != session.maze().remainingPellets()) {
            bakePellets();
        }
        pulse += dt;
        Gdx.gl.glClearColor(0.015f, 0.02f, 0.05f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        batch.begin(camera);
        batch.render(staticInstance, environment);
        if (pelletInstance != null) {
            batch.render(pelletInstance, environment);
        }

        pacInstance.transform.setToTranslation(
                session.player().mover.x,
                0.42f,
                session.player().mover.y);
        face(pacInstance, session.player().mover.direction);
        batch.render(pacInstance, environment);

        for (int i = 0; i < session.ghosts().size(); i++) {
            Ghost ghost = session.ghosts().get(i);
            ModelInstance instance = ghostInstances[i];
            tintGhost(instance, ghost);
            instance.transform.setToTranslation(ghost.mover.x, 0.4f, ghost.mover.y);
            batch.render(instance, environment);
        }
        batch.end();
    }

    private void bakePellets() {
        if (pelletModel != null) {
            pelletModel.dispose();
            pelletModel = null;
            pelletInstance = null;
        }
        if (maze == null) {
            return;
        }
        builder.begin();
        builder.node();
        MeshPartBuilder dots = builder.part("dots", GL20.GL_TRIANGLES, USAGE, pelletMat);
        boolean anyDot = false;
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                if (maze.tile(x, y) == TileType.DOT) {
                    appendBox(dots, x, 0.2f, y, 0.2f, 0.2f, 0.2f);
                    anyDot = true;
                }
            }
        }
        if (!anyDot) {
            appendBox(dots, 0f, -10f, 0f, 0.01f, 0.01f, 0.01f);
        }
        builder.node();
        MeshPartBuilder powers = builder.part("powers", GL20.GL_TRIANGLES, USAGE, powerMat);
        boolean anyPower = false;
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                if (maze.tile(x, y) == TileType.POWER) {
                    float scale = 1f + 0.08f * (float) Math.sin(pulse * 6f);
                    appendBox(powers, x, 0.28f, y, 0.42f * scale, 0.42f * scale, 0.42f * scale);
                    anyPower = true;
                }
            }
        }
        if (!anyPower) {
            appendBox(powers, 0f, -10f, 0f, 0.01f, 0.01f, 0.01f);
        }
        pelletModel = builder.end();
        pelletInstance = new ModelInstance(pelletModel);
        bakedPellets = maze.remainingPellets();
    }

    private void appendTiles(MeshPartBuilder part, Maze maze, TileType type,
                             float y, float sx, float sy, float sz) {
        for (int row = 0; row < maze.height(); row++) {
            for (int col = 0; col < maze.width(); col++) {
                if (maze.tile(col, row) == type) {
                    appendBox(part, col, y, row, sx, sy, sz);
                }
            }
        }
    }

    private void appendBox(MeshPartBuilder part, float x, float y, float z,
                           float sx, float sy, float sz) {
        boxTransform.idt().translate(x, y, z).scale(sx, sy, sz);
        BoxShapeBuilder.build(part, boxTransform);
    }

    private void frameMaze() {
        float w = maze.width();
        float h = maze.height();
        float cx = w / 2f - 0.5f;
        float cz = h / 2f - 0.5f;
        camera.fieldOfView = 32f;
        float aspect = camera.viewportWidth / Math.max(1f, camera.viewportHeight);
        float halfFov = (float) Math.toRadians(camera.fieldOfView * 0.5);
        float worldHeight = (h + 2.4f);
        float worldWidth = (w + 2.4f) / Math.max(0.5f, aspect);
        float cover = Math.max(worldHeight, worldWidth) * 0.5f;
        float height = cover / (float) Math.tan(halfFov);
        camera.position.set(cx, height, cz + height * 0.08f);
        lookAt.set(cx, 0f, cz);
        camera.up.set(0f, 1f, 0f);
        camera.lookAt(lookAt);
        camera.near = 0.5f;
        camera.far = height + 40f;
        camera.update();
    }

    private static void face(ModelInstance instance, Direction direction) {
        if (direction == Direction.NONE) {
            return;
        }
        float yaw = switch (direction) {
            case RIGHT -> 0f;
            case LEFT -> 180f;
            case DOWN -> -90f;
            case UP -> 90f;
            case NONE -> 0f;
        };
        instance.transform.rotate(Vector3.Y, yaw);
    }

    private void tintGhost(ModelInstance instance, Ghost ghost) {
        if (ghost.state == GhostState.EATEN) {
            tint.set(0.75f, 0.85f, 1f, 1f);
        } else if (ghost.state == GhostState.FRIGHTENED) {
            boolean blink = pulse % 0.4f > 0.2f;
            tint.set(blink ? 0.25f : 0.85f, 0.35f, 1f, 1f);
        } else {
            int rgba = Ghost.COLORS[ghost.index % Ghost.COLORS.length][0];
            tint.set((rgba >>> 24 & 0xff) / 255f, (rgba >>> 16 & 0xff) / 255f,
                    (rgba >>> 8 & 0xff) / 255f, 1f);
        }
        instance.materials.get(0).set(ColorAttribute.createDiffuse(tint));
    }

    private static Texture bricks() {
        Pixmap pixmap = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.18f, 0.28f, 0.62f, 1f);
        pixmap.fill();
        pixmap.setColor(0.08f, 0.1f, 0.22f, 1f);
        for (int y = 0; y < 32; y += 8) {
            pixmap.drawLine(0, y, 31, y);
        }
        for (int y = 0; y < 32; y += 8) {
            int offset = (y / 8) % 2 == 0 ? 0 : 16;
            for (int x = offset; x < 32; x += 16) {
                pixmap.drawLine(x, y, x, y + 7);
            }
        }
        pixmap.setColor(0.55f, 0.7f, 1f, 1f);
        pixmap.drawRectangle(0, 0, 32, 32);
        Texture texture = new Texture(pixmap);
        texture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pixmap.dispose();
        return texture;
    }

    public void dispose() {
        batch.dispose();
        if (staticModel != null) {
            staticModel.dispose();
        }
        if (pelletModel != null) {
            pelletModel.dispose();
        }
        pacModel.dispose();
        ghostModel.dispose();
        brickTexture.dispose();
    }
}
