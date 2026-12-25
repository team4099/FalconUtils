package org.team4099.lib.controller

import org.team4099.lib.units.Acceleration
import org.team4099.lib.units.UnitKey
import org.team4099.lib.units.Value
import org.team4099.lib.units.Velocity
import org.team4099.lib.units.base.Time
import org.team4099.lib.units.base.inSeconds
import org.team4099.lib.units.base.seconds
import org.wpilib.math.trajectory.TrapezoidProfile as WPITrapezoidProfile
import org.wpilib.math.trajectory.TrapezoidProfileSample as WPITrapezoidProfileSample

class TrapezoidProfile<U : UnitKey>
private constructor(
    private val trapezoidProfile: WPITrapezoidProfile,
) {
  data class Constraints<U : UnitKey>(
      val maxVelocity: Value<Velocity<U>>,
      val maxAcceleration: Value<Acceleration<U>>,
  ) {
    internal val wpiConstraints =
        WPITrapezoidProfile.Constraints(maxVelocity.value, maxAcceleration.value)
  }

  class State<U : UnitKey>(position: Value<U>, velocity: Value<Velocity<U>>) {
    val wpiState = WPITrapezoidProfile.State(position.value, velocity.value)

    var position: Value<U>
      get() = Value(wpiState.position)
      set(value) {
        wpiState.position = value.value
      }

    var velocity: Value<Velocity<U>>
      get() = Value(wpiState.velocity)
      set(value) {
        wpiState.velocity = value.value
      }

    constructor() : this(Value(0.0), Value(0.0))

    constructor(
        state: WPITrapezoidProfile.State,
    ) : this(Value(state.position), Value(state.velocity))

    override fun equals(other: Any?) = other is State<*> && wpiState == other.wpiState

    override fun hashCode() = wpiState.hashCode()
  }

  class Sample<U : UnitKey>
  internal constructor(internal val wpiSample: WPITrapezoidProfileSample) {
    val time: Time
      get() = wpiSample.time.seconds

    val position: Value<U>
      get() = Value(wpiSample.position)

    val velocity: Value<Velocity<U>>
      get() = Value(wpiSample.velocity)

    val acceleration: Value<Acceleration<U>>
      get() = Value(wpiSample.acceleration)
  }

  val samples: List<Sample<U>>
    get() = trapezoidProfile.getSamples().map { Sample(it) }

  fun sampleAt(t: Time): Sample<U> {
    return Sample(trapezoidProfile.sampleAt(t.inSeconds))
  }

  fun interpolate(start: Sample<U>, end: Sample<U>, t: Double): Sample<U> {
    return Sample(trapezoidProfile.interpolate(start.wpiSample, end.wpiSample, t))
  }

  fun start(): Sample<U> {
    return Sample(trapezoidProfile.start())
  }

  fun end(): Sample<U> {
    return Sample(trapezoidProfile.end())
  }

  fun duration(): Time {
    return trapezoidProfile.duration().seconds
  }

  companion object {
    fun <U : UnitKey> generate(
        constraints: Constraints<U>,
        current: State<U>,
        goal: State<U>,
    ): TrapezoidProfile<U> {
      return TrapezoidProfile(
          WPITrapezoidProfile.generate(constraints.wpiConstraints, current.wpiState, goal.wpiState))
    }
  }
}
