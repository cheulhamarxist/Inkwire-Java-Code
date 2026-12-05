// This file belongs to the FTC team code package, so the robot system can find and load it.
package org.firstinspires.ftc.teamcode;

// Imports the base class that runs one OpMode from start to stop in a controlled sequence.
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
// Imports the annotation that makes this class appear as a TeleOp program on the Driver Station.
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
// Imports the FTC motor type used to control DC motors by name and read or set their state.
import com.qualcomm.robotcore.hardware.DcMotor;
// Imports motor direction constants that can reverse or keep the normal spin direction.
import com.qualcomm.robotcore.hardware.DcMotorSimple;

// Registers this class for the TeleOp menu and gives it the display name and menu group.
@TeleOp(name = "FullRobotTeleOp", group = "TeleOp")
// Defines the OpMode class and inherits FTC helper methods such as waitForStart() and opModeIsActive().
public class FullRobotTeleOp extends LinearOpMode {

    // Stores the left drive motor using the hardware configured on port 0.
    private DcMotor left_motor; // The left wheel motor is stored in this object.
    // Stores the right drive motor using the hardware configured on port 1.
    private DcMotor right_motor; // The right wheel motor is stored in this object.
    // Stores the intake roller motor using the hardware configured on port 2.
    private DcMotor intake_motor; // The intake roller motor is stored in this object.
    // Stores the launcher motor using the hardware configured on port 3.
    private DcMotor launcher_motor; // The launcher motor is stored in this object.

    // The deadzone ignores tiny joystick movements and prevents unwanted robot drift.
    private static final double DEADZONE = 0.08;
    // The speed multiplier scales final drivetrain power; 1.0 means full configured speed.
    private static final double SPEED_MULT = 1.0;

    // Starts the launcher selection at level zero, where it has no motor power.
    private int launchLevel = 0;
    // Remembers whether D-pad up was pressed during the previous loop.
    private boolean dpadUpLast = false;
    // Remembers whether D-pad down was pressed during the previous loop.
    private boolean dpadDownLast = false;
    // Maps each of the six launcher levels 0-5 to a motor power from 0.0 to 1.0.
    private final double[] LAUNCH_SPEED = { 0.0, 0.2, 0.4, 0.6, 0.8, 1.0 };

    // Marks this method as the required implementation of LinearOpMode's main method.
    @Override
    // Contains all setup and repeated control code for this OpMode.
    public void runOpMode() {
        // Finds the left drive motor in the robot configuration and assigns it to left_motor.
        left_motor = hardwareMap.get(DcMotor.class, "left_motor");
        // Finds the right drive motor in the robot configuration and assigns it to right_motor.
        right_motor = hardwareMap.get(DcMotor.class, "right_motor");
        // Finds the intake motor in the robot configuration and assigns it to intake_motor.
        intake_motor = hardwareMap.get(DcMotor.class, "intake_motor");
        // Finds the launcher motor in the robot configuration and assigns it to launcher_motor.
        launcher_motor = hardwareMap.get(DcMotor.class, "launcher_motor");

        // Reverses left motor output so positive power moves the left side forward.
        left_motor.setDirection(DcMotorSimple.Direction.REVERSE);
        // Keeps right motor output in its normal positive-forward direction.
        right_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        // Keeps intake motor output in its normal positive-forward direction.
        intake_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        // Keeps launcher motor output in its normal positive-forward direction.
        launcher_motor.setDirection(DcMotorSimple.Direction.FORWARD);

        // Resets the left motor encoder position to zero for a known starting position.
        left_motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        // Resets the right motor encoder position to zero for a known starting position.
        right_motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        // Enables encoder-based speed control for the left motor.
        left_motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // Enables encoder-based speed control for the right motor.
        right_motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Runs the intake directly from power values because it does not need encoder control.
        intake_motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        // Runs the launcher directly from power values because it does not need encoder control.
        launcher_motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Makes the left wheel resist motion when power reaches zero.
        left_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // Makes the right wheel resist motion when power reaches zero.
        right_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // Makes the intake roller resist motion when power reaches zero.
        intake_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // Lets the launcher coast to a stop instead of mechanically braking.
        launcher_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Pauses setup here and waits until the Driver Station says the OpMode can start.
        waitForStart();

        // Repeatedly reads controls and updates motors while the OpMode is active.
        while (opModeIsActive()) {
            // Reads the left stick vertically and negates it so pushing forward produces positive y.
            double y = -gamepad1.left_stick_y;
            // Reads the right stick horizontally to determine left and right wheel turning.
            double rx = gamepad1.right_stick_x;

            // Checks whether forward/backward input is too small to be intentional.
            if (Math.abs(y) < DEADZONE)
                // Changes tiny forward/backward input to exactly zero.
                y = 0;
            // Checks whether turning input is too small to be intentional.
            if (Math.abs(rx) < DEADZONE)
                // Changes tiny turning input to exactly zero.
                rx = 0;

            // Adds forward speed and rotation so the left side can move faster or slower.
            double leftPower = y + rx;
            // Subtracts rotation from forward speed to turn the robot in the opposite direction.
            double rightPower = y - rx;

            // Finds a scaling value of at least 1.0 or the largest requested motor magnitude.
            double max = Math.max(1.0, Math.max(Math.abs(leftPower), Math.abs(rightPower)));
            // Scales left power down when needed and applies the overall speed multiplier.
            leftPower = (leftPower / max) * SPEED_MULT;
            // Scales right power down when needed and applies the overall speed multiplier.
            rightPower = (rightPower / max) * SPEED_MULT;

            // Sends the final left-wheel power command to the left motor.
            left_motor.setPower(leftPower);
            // Sends the final right-wheel power command to the right motor.
            right_motor.setPower(rightPower);

            // Initializes intake power to stopped before controller triggers are checked.
            double intakePower = 0.0;
            // Checks whether the right trigger is pressed beyond the small starting threshold.
            if (gamepad1.right_trigger > 0.05) {
                // Uses the right trigger amount to run the intake forward at proportional power.
                intakePower = gamepad1.right_trigger;
            // If the right trigger is not pressed, checks the left trigger instead.
            } else if (gamepad1.left_trigger > 0.05) {
                // Negates the left trigger amount to run the intake backward as an outtake.
                intakePower = -gamepad1.left_trigger;
            }
            // Sends the chosen intake or outtake power to the intake motor.
            intake_motor.setPower(intakePower);

            // Copies the current D-pad up state so it can be compared with the previous loop.
            boolean dpadUpNow = gamepad1.dpad_up;
            // Copies the current D-pad down state so it can be compared with the previous loop.
            boolean dpadDownNow = gamepad1.dpad_down;

            // Detects a newly pressed D-pad up rather than a button held over many loops.
            if (dpadUpNow && !dpadUpLast)
                // Raises the launcher speed level by one when D-pad up is newly pressed.
                launchLevel++;
            // Detects a newly pressed D-pad down rather than a button held over many loops.
            if (dpadDownNow && !dpadDownLast)
                // Lowers the launcher speed level by one when D-pad down is newly pressed.
                launchLevel--;

            // Limits launchLevel to the valid range from 0 through 5.
            launchLevel = Math.max(0, Math.min(5, launchLevel));
            // Uses launchLevel as an array index and sends that configured power to the launcher.
            launcher_motor.setPower(LAUNCH_SPEED[launchLevel]);

            // Saves D-pad up's current state for comparison during the next loop.
            dpadUpLast = dpadUpNow;
            // Saves D-pad down's current state for comparison during the next loop.
            dpadDownLast = dpadDownNow;

            // Displays left and right final drivetrain powers on the Driver Station.
            telemetry.addData("Drive (L / R)", "%.2f / %.2f", leftPower, rightPower);
            // Displays the proportional intake or outtake power on the Driver Station.
            telemetry.addData("Intake Power", "%.2f", intakePower);
            // Displays the launcher level and corresponding motor power on the Driver Station.
            telemetry.addData("Launcher Level", "%d (%.1f power)", launchLevel, LAUNCH_SPEED[launchLevel]);
            // Sends all queued telemetry values to the Driver Station display.
            telemetry.update();
        }
        // The repeated loop ends only after opModeIsActive() becomes false.
    }
    // The runOpMode method implementation ends here.
}
// The FullRobotTeleOp class definition ends here.
