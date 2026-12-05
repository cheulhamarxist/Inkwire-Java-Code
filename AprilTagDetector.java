package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name="AprilTagDetector", group="TeleOp")
public class AprilTagDetector extends LinearOpMode {

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    @Override
    public void runOpMode() {

        // 1. Initialize AprilTag Processor
        aprilTag = AprilTagProcessor.easyCreateWithDefaults();

        // 2. Initialize VisionPortal using webcam "Webcam 1"
        visionPortal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), aprilTag);

        telemetry.addData("Status", "Initialized. Waiting for start...");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            List<AprilTagDetection> currentDetections = aprilTag.getDetections();
            telemetry.addData("# AprilTags Detected", currentDetections.size());

            // Iterate through every detected AprilTag
            for (AprilTagDetection detection : currentDetections) {
                if (detection.ftcPose != null) {
                    telemetry.addLine(String.format("\nTag Detected!"));
                    telemetry.addLine(String.format("Range: %6.1f in | Yaw: %6.1f deg | Bearing: %6.1f deg", 
                            detection.ftcPose.range, detection.ftcPose.yaw, detection.ftcPose.bearing));
                    telemetry.addLine(String.format("X: %6.1f in | Y: %6.1f in | Z: %6.1f in", 
                            detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z));
                } else {
                    telemetry.addLine("\nTag detected (No Pose)");
                }
            }

            telemetry.update();
            sleep(20);
        }

        // Close VisionPortal to release camera hardware resources
        visionPortal.close();
    }
}
