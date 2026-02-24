package org.example;

import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.highgui.HighGui;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

import java.util.ArrayList;
import java.util.List;

public class Main {

    static {
        nu.pattern.OpenCV.loadLocally();
    }

    public static void main(String[] args) {
        VideoCapture camera = new VideoCapture(0, Videoio.CAP_DSHOW);

        if (!camera.isOpened()) {
            System.err.println("Erro ao abrir a câmera");
            return;
        }

        Mat frame = new Mat();

        while (true){
            camera.read(frame);
            HighGui.imshow("Webcam", frame);

            // PRÉ-PROCESSAMENTO
            Imgproc.cvtColor(frame, frame, Imgproc.COLOR_BGR2GRAY); // escala cinza (melhor processamento de diferença)
            Imgproc.GaussianBlur(frame, frame, new Size(5,5), 0); // reduz ruído
            Imgproc.threshold(frame, frame, 100, 255, Imgproc.THRESH_BINARY); // branco e preto

            // CONTORNOS
            List<MatOfPoint> contours = new ArrayList<>();
            Mat hierarchy = new Mat();

            Imgproc.findContours(
                    frame,
                    contours,
                    hierarchy,
                    Imgproc.RETR_EXTERNAL,
                    Imgproc.CHAIN_APPROX_NONE
            );

            Imgproc.cvtColor(frame, frame, Imgproc.COLOR_GRAY2BGR);

            Imgproc.drawContours(
                    frame,
                    contours,
                    -1,
                    new Scalar(0, 255, 0), // verde
                    2
            );

            // MAIOR CONTORNO

            double maxArea = 0;
            int maxIndex = -1;

            for (int i = 0; i < contours.size(); i++) {
                double area = Imgproc.contourArea(contours.get(i));

                if (area > maxArea) {
                    maxArea = area;
                    maxIndex = i;
                }
            }

            if (maxIndex != -1) {
                Imgproc.drawContours(
                        frame,
                        contours,
                        maxIndex,
                        new Scalar(0, 0, 255),
                        3
                );
            }



            if(HighGui.waitKey(30) == 27) {
                System.out.println("Câmera desativada.");
                break;
            }
        }

        camera.release();
        HighGui.destroyAllWindows();
    }
}