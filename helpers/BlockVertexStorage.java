package com.cellular.cellular.helpers;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class BlockVertexStorage {

    public static record VertexConnection(Vec3 vertexA, Vec3 vertexB) {
        public void drawConnection(ServerLevel level, double stepSize, ParticleOptions particles, int count){
            if(stepSize <= 0) throw new IllegalArgumentException("stepSize can not be lower than or equal to 0");

            LevelHandler.drawParticleRay(level, vertexA, vertexB, stepSize, particles, count);
        }

        public void drawConnection(ServerLevel level, ParticleOptions particles, int resolution, int count){
            if(resolution < 1) throw new IllegalArgumentException("resolution can not be lower than or equal to 0");

            double stepSize = 1/(double)resolution;
            LevelHandler.drawParticleRay(level, vertexA, vertexB, stepSize, particles, count);
        }

        public void drawVertices(ServerLevel level, ParticleOptions particles, int count){
            level.sendParticles(
                particles, //particles
                vertexA.x, vertexA.y, vertexA.z, //position (x,y,z)
                count, //count
                0, 0, 0, //spread (x,y,z)
                0 //speed
            );

            level.sendParticles(
                particles, //particles
                vertexB.x, vertexB.y, vertexB.z, //position (x,y,z)
                count, //count
                0, 0, 0, //spread (x,y,z)
                0 //speed
            );
        }

        @Override
        public final boolean equals(Object arg0) {
            if(arg0 == this) return true;
            if(!(arg0 instanceof VertexConnection connection)) return false;
            return (vertexA.equals(connection.vertexA()) && vertexB.equals(connection.vertexB())) ||
            (vertexA.equals(connection.vertexB()) && vertexB.equals(connection.vertexA()));
        }

        @Override
        public final int hashCode() {
            return vertexA.hashCode() + vertexB.hashCode();
        }

        @Override
        public final String toString() {
            return "connection betweene: "+vertexA+" & "+vertexB+" of length: "+vertexA.distanceTo(vertexB);
        }
    }

    private Set<VertexConnection> connections = new HashSet<>();
    private Map<BlockPos, Set<VertexConnection>> storage = new HashMap<>();

    public BlockVertexStorage(){}

    public BlockVertexStorage(BlockPos... positions){
        for(BlockPos pos : positions){
            addVertices(pos);
        }
    }

    public BlockVertexStorage(Collection<BlockPos> positions){
        for(BlockPos pos : positions){
            addVertices(pos);
        }
    }

    public void addVertices(BlockPos pos){
        Set<VertexConnection> connections = new HashSet<>();

        Vec3 origin = new Vec3(pos.getX(), pos.getY(), pos.getZ());      //(0,0,0)
        Vec3 originR = origin.add(1, 0, 0); //(1,0,0)
        Vec3 originU = origin.add(0, 1, 0); //(0,1,0)
        Vec3 originF = origin.add(0, 0, 1); //(0,0,1)

        Vec3 originOppositeL = origin.add(0, 1, 1);  //(0,1,1)
        Vec3 originOppositeD = origin.add(1, 0, 1);  //(1,0,1)
        Vec3 originOppositeB = origin.add(1, 1, 0);  //(1,1,0)
        Vec3 originOpposite = origin.add(1, 1, 1);   //(1,1,1)

        connections.add(new VertexConnection(origin, originR));
        connections.add(new VertexConnection(origin, originU));
        connections.add(new VertexConnection(origin, originF));

        connections.add(new VertexConnection(originOpposite, originOppositeL));
        connections.add(new VertexConnection(originOpposite, originOppositeD));
        connections.add(new VertexConnection(originOpposite, originOppositeB));

        connections.add(new VertexConnection(originR, originOppositeD));
        connections.add(new VertexConnection(originR, originOppositeB));

        connections.add(new VertexConnection(originU, originOppositeB));
        connections.add(new VertexConnection(originU, originOppositeL));

        connections.add(new VertexConnection(originF, originOppositeL));
        connections.add(new VertexConnection(originF, originOppositeD));

        storage.put(pos, connections);
        this.connections.addAll(connections);
    }

    public void drawParticleFrame(ServerLevel level, double stepSize, ParticleOptions particles, int count){
        if(stepSize <= 0) throw new IllegalArgumentException("stepSize can not be lower than or equal to 0");
        
        Set<VertexConnection> drawnConnections = new HashSet<>();

        for(VertexConnection connection : connections){
            if(drawnConnections.contains(connection)) continue;
            connection.drawConnection(level, stepSize, particles, count);
            drawnConnections.add(connection);
        }
    }

    public void drawParticleFrame(BlockPos pos, ServerLevel level, double stepSize, ParticleOptions particles, int count){
        if(stepSize <= 0) throw new IllegalArgumentException("stepSize can not be lower than or equal to 0");

        for(VertexConnection connection : storage.get(pos)){
            connection.drawConnection(level, stepSize, particles, count);
        }
    }

    public void drawParticleFrame(ServerLevel level, ParticleOptions particles, int resolution, int count){
        if(resolution < 1) throw new IllegalArgumentException("resolution can not be lower than or equal to 0");

        Set<VertexConnection> drawnConnections = new HashSet<>();
        double stepSize = 1/(double)resolution;

        for(VertexConnection connection : connections){
            if(drawnConnections.contains(connection)) continue;
            connection.drawConnection(level, stepSize, particles, count);
            drawnConnections.add(connection);
        }
    }

    public void drawParticleFrame(BlockPos pos, ServerLevel level, ParticleOptions particles, int resolution, int count){
        if(resolution < 1) throw new IllegalArgumentException("resolution can not be lower than or equal to 0");

        double stepSize = 1/(double)resolution;

        for(VertexConnection connection : storage.get(pos)){
            connection.drawConnection(level, stepSize, particles, count);
        }
    }

    public void drawVertices(ServerLevel level, ParticleOptions particles, int count){
        Set<Vec3> vertices = getVertices();

        for(Vec3 vertex : vertices){
            level.sendParticles(
                particles, //particles
                vertex.x, vertex.y, vertex.z, //position (x,y,z)
                count, //count
                0, 0, 0, //spread (x,y,z)
                0 //speed
            );
        }
    }

    public void drawVertices(BlockPos pos, ServerLevel level, ParticleOptions particles, int count){
        Set<Vec3> vertices = getVertices(pos);

        for(Vec3 vertex : vertices){
            level.sendParticles(
                particles, //particles
                vertex.x, vertex.y, vertex.z, //position (x,y,z)
                count, //count
                0, 0, 0, //spread (x,y,z)
                0 //speed
            );
        }
    }

    public Set<Vec3> getVertices(){
        Set<Vec3> vertices = new HashSet<>();
        for(VertexConnection connection : connections){
            vertices.add(connection.vertexA());
            vertices.add(connection.vertexB());
        }

        return vertices;
    }

    public Set<Vec3> getVertices(BlockPos pos){
        Set<Vec3> vertices = new HashSet<>();
        for(VertexConnection connection : storage.get(pos)){
            vertices.add(connection.vertexA());
            vertices.add(connection.vertexB());
        }

        return vertices;
    }

    public Set<VertexConnection> getConnections(){
        return Set.copyOf(connections);
    }

    public Set<VertexConnection> getConnections(BlockPos pos){
        return Set.copyOf(storage.get(pos));
    }
}
