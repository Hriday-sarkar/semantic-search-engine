
import ai.onnxruntime.NodeInfo;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import ai.onnxruntime.TensorInfo;

import java.util.Map;

public class ModelInspector {

    public static void main(String[] args) {

        String modelPath = "model/model.onnx";

        OrtEnvironment environment = null;
        OrtSession session = null;

        try {

            System.out.println("========================================");
            System.out.println("       ONNX MODEL INSPECTOR");
            System.out.println("========================================");
            System.out.println();

            System.out.println("Loading model:");
            System.out.println(modelPath);
            System.out.println();

            environment =
                    OrtEnvironment.getEnvironment();

            OrtSession.SessionOptions options =
                    new OrtSession.SessionOptions();

            session =
                    environment.createSession(
                            modelPath,
                            options);

            System.out.println("Model loaded successfully.");
            System.out.println();

            System.out.println("INPUTS");
            System.out.println("----------------------------------------");

            for (Map.Entry<String, NodeInfo> entry :
                    session.getInputInfo().entrySet()) {

                System.out.println(
                        "Name: " + entry.getKey());

                NodeInfo nodeInfo =
                        entry.getValue();

                if (nodeInfo.getInfo()
                        instanceof TensorInfo) {

                    TensorInfo tensorInfo =
                            (TensorInfo) nodeInfo.getInfo();

                    System.out.println(
                            "Type: " +
                            tensorInfo.type);

                    System.out.println(
                            "Shape: " +
                            java.util.Arrays.toString(
                                    tensorInfo.getShape()));
                }

                System.out.println();
            }

            System.out.println("OUTPUTS");
            System.out.println("----------------------------------------");

            for (Map.Entry<String, NodeInfo> entry :
                    session.getOutputInfo().entrySet()) {

                System.out.println(
                        "Name: " + entry.getKey());

                NodeInfo nodeInfo =
                        entry.getValue();

                if (nodeInfo.getInfo()
                        instanceof TensorInfo) {

                    TensorInfo tensorInfo =
                            (TensorInfo) nodeInfo.getInfo();

                    System.out.println(
                            "Type: " +
                            tensorInfo.type);

                    System.out.println(
                            "Shape: " +
                            java.util.Arrays.toString(
                                    tensorInfo.getShape()));
                }

                System.out.println();
            }

        } catch (Exception e) {

            System.out.println(
                    "ERROR:");

            e.printStackTrace();

        } finally {

    if (session != null) {
        try {
            session.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    if (environment != null) {
        try {
            environment.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
    }
}

