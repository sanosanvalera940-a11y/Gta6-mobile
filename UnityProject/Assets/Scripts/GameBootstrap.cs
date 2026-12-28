using UnityEngine;

public class GameBootstrap : MonoBehaviour
{
    private CharacterController player;
    private Transform cameraRig;
    private Vector2 moveInput;
    private float yaw;
    private float pitch = 15f;
    private bool sprint;
    private GUIStyle labelStyle, buttonStyle;

    void Start()
    {
        Application.targetFrameRate = 60;
        Screen.orientation = ScreenOrientation.LandscapeLeft;
        RenderSettings.ambientLight = new Color(0.55f, 0.58f, 0.62f);

        var ground = GameObject.CreatePrimitive(PrimitiveType.Plane);
        ground.name = "Prototype Ground";
        ground.transform.localScale = new Vector3(20, 1, 20);
        ground.GetComponent<Renderer>().material = MakeMaterial(new Color(0.19f, 0.28f, 0.22f));

        for (int i = 0; i < 28; i++)
        {
            var block = GameObject.CreatePrimitive(PrimitiveType.Cube);
            block.name = "City Block";
            block.transform.position = new Vector3(Random.Range(-75, 75), Random.Range(2, 8), Random.Range(-75, 75));
            block.transform.localScale = new Vector3(Random.Range(5, 13), block.transform.position.y * 2, Random.Range(5, 13));
            block.GetComponent<Renderer>().material = MakeMaterial(new Color(0.28f, 0.30f, 0.34f));
        }

        var sun = new GameObject("Sun").AddComponent<Light>();
        sun.type = LightType.Directional;
        sun.intensity = 1.2f;
        sun.transform.rotation = Quaternion.Euler(50, -30, 0);

        var actor = GameObject.CreatePrimitive(PrimitiveType.Capsule);
        actor.name = "Player";
        actor.transform.position = new Vector3(0, 1, 0);
        Destroy(actor.GetComponent<CapsuleCollider>());
        player = actor.AddComponent<CharacterController>();
        player.height = 1.8f;
        player.radius = 0.35f;

        var cam = new GameObject("Follow Camera").AddComponent<Camera>();
        cam.tag = "MainCamera";
        cameraRig = cam.transform;
        cameraRig.position = new Vector3(0, 4, -6);
        cameraRig.LookAt(actor.transform.position + Vector3.up);

        labelStyle = new GUIStyle(GUI.skin.label) { fontSize = 24, normal = { textColor = Color.white } };
        buttonStyle = new GUIStyle(GUI.skin.button) { fontSize = 22 };
    }

    Material MakeMaterial(Color color)
    {
        var mat = new Material(Shader.Find("Standard"));
        mat.color = color;
        return mat;
    }

    void Update()
    {
        if (player == null) return;
        Vector3 forward = cameraRig.forward; forward.y = 0; forward.Normalize();
        Vector3 right = cameraRig.right; right.y = 0; right.Normalize();
        Vector3 direction = forward * moveInput.y + right * moveInput.x;
        float speed = sprint ? 8f : 4.5f;
        player.Move((direction * speed + Vector3.down * 9f) * Time.deltaTime);
        if (direction.sqrMagnitude > 0.01f)
            player.transform.rotation = Quaternion.Slerp(player.transform.rotation, Quaternion.LookRotation(direction), 12f * Time.deltaTime);
        cameraRig.position = Vector3.Lerp(cameraRig.position, player.transform.position + new Vector3(0, 3.5f, -5.5f), 8f * Time.deltaTime);
        cameraRig.LookAt(player.transform.position + Vector3.up * 1.1f);
    }

    void OnGUI()
    {
        if (labelStyle == null) return;
        GUI.Label(new Rect(20, 15, 500, 45), "VICE CITY STORIES — UNITY PROTOTYPE", labelStyle);
        GUI.Label(new Rect(20, 55, 500, 35), "Prototype build • Mobile controls", labelStyle);
        float w = 100, h = 70, pad = 24;
        float x = pad, y = Screen.height - h - pad;
        if (GUI.RepeatButton(new Rect(x + w, y - h, w, h), "▲", buttonStyle)) moveInput.y = 1;
        else if (GUI.RepeatButton(new Rect(x + w, y + h, w, h), "▼", buttonStyle)) moveInput.y = -1;
        else if (GUI.RepeatButton(new Rect(x, y, w, h), "◀", buttonStyle)) moveInput.x = -1;
        else if (GUI.RepeatButton(new Rect(x + 2*w, y, w, h), "▶", buttonStyle)) moveInput.x = 1;
        else moveInput = Vector2.zero;

        sprint = GUI.RepeatButton(new Rect(Screen.width - 150, Screen.height - 110, 125, 75), "RUN", buttonStyle);
        GUI.Label(new Rect(Screen.width - 220, 20, 200, 40), "MISSION: FREE ROAM", labelStyle);
    }
}
