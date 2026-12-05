package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "FullRobotTeleOp", group = "TeleOp")
public class FullRobotTeleOp extends LinearOpMode {

    // Motors (Ports 0-3 on REV Control Hub)
    private DcMotor left_motor;     // Port 0
    private DcMotor right_motor;    // Port 1
    private DcMotor intake_motor;   // Port 2
    private DcMotor launcher_motor; // Port 3

    // Drive tuning
    private static final double DEADZONE = 0.08;
    private static final double SPEED_MULT = 1.0;

    // Launcher speed levels (0 to 5)
    private int launchLevel = 0;
    private boolean dpadUpLast = false;
    private boolean dpadDownLast = false;
    private final double[] LAUNCH_SPEED = {0.0, 0.2, 0.4, 0.6, 0.8, 1.0};

    @Override
    public void runOpMode() {
        // 1. Hardware Mapping (Match these exact names in Robot Configuration)
        left_motor     = hardwareMap.get(DcMotor.class, "left_motor");
        right_motor    = hardwareMap.get(DcMotor.class, "right_motor");
        intake_motor   = hardwareMap.get(DcMotor.class, "intake_motor");
        launcher_motor = hardwareMap.get(DcMotor.class, "launcher_motor");

        // 2. Motor Directions (Flip FORWARD/REVERSE if any wheel/roller spins backwards)
        left_motor.setDirection(DcMotorSimple.Direction.REVERSE);
        right_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        intake_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        launcher_motor.setDirection(DcMotorSimple.Direction.FORWARD);

        // 3. Motor Modes
        left_motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        right_motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        left_motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        right_motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intake_motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        launcher_motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // 4. Zero Power Behavior
        left_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        right_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launcher_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        waitForStart();

        while (opModeIsActive()) {
            // ================= DRIVETRAIN (Gamepad 1 Sticks) =================
            double y  = -gamepad1.left_stick_y;  // Forward / Backward
            double rx =  gamepad1.right_stick_x; // Turning

            if (Math.abs(y) < DEADZONE) y = 0;
            if (Math.abs(rx) < DEADZONE) rx = 0;

            double leftPower  = y + rx;
            double rightPower = y - rx;

            double max = Math.max(1.0, Math.max(Math.abs(leftPower), Math.abs(rightPower)));
            leftPower  = (leftPower / max) * SPEED_MULT;
            rightPower = (rightPower / max) * SPEED_MULT;

            left_motor.setPower(leftPower);
            right_motor.setPower(rightPower);

            // ================= INTAKE (Gamepad 1 Triggers) =================
            double intakePower = 0.0;
            if (gamepad1.right_trigger > 0.05) {
                intakePower = gamepad1.right_trigger;   // Intake IN
            } else if (gamepad1.left_trigger > 0.05) {
                intakePower = -gamepad1.left_trigger;   // Outtake OUT
            }
            intake_motor.setPower(intakePower);

            // ================= LAUNCHER SPEED (Gamepad 1 D-Pad Up/Down) =================
            boolean dpadUpNow = gamepad1.dpad_up;
            boolean dpadDownNow = gamepad1.dpad_down;

            if (dpadUpNow && !dpadUpLast) launchLevel++;
            if (dpadDownNow && !dpadDownLast) launchLevel--;

            launchLevel = Math.max(0, Math.min(5, launchLevel));
            launcher_motor.setPower(LAUNCH_SPEED[launchLevel]);

            dpadUpLast = dpadUpNow;
            dpadDownLast = dpadDownNow;

            // ================= TELEMETRY =================
            telemetry.addData("Drive (L / R)", "%.2f / %.2f", leftPower, rightPower);
            telemetry.addData("Intake Power", "%.2f", intakePower);
            telemetry.addData("Launcher Level", "%d (%.1f power)", launchLevel, LAUNCH_SPEED[launchLevel]);
            telemetry.update();
        }
    }
}
