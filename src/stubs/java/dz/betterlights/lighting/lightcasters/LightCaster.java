package dz.betterlights.lighting.lightcasters;

import com.jme3.math.Vector3f;
import dz.betterlights.lighting.lightcasters.features.ILightConfig;

/** Compile time stub, see libs/README.md */
public abstract class LightCaster implements ILightConfig<LightCaster>
{
    @Override
    public boolean isEnabled()
    {
        return false;
    }

    @Override
    public LightCaster setEnabled(boolean enabled)
    {
        return this;
    }

    public void setPermanent(boolean permanent)
    {}

    public LightCaster pos(float x, float y, float z)
    {
        return this;
    }

    public LightCaster direction(float x, float y, float z)
    {
        return this;
    }

    public LightCaster color(float r, float g, float b)
    {
        return this;
    }

    public float getDistance()
    {
        return 0;
    }

    public float getOuterAngle()
    {
        return 0;
    }

    public float getInnerAngle()
    {
        return 0;
    }

    public Vector3f getColor()
    {
        return null;
    }
}
