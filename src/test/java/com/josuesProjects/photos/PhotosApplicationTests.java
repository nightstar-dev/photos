package com.josuesProjects.photos;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={
 "spring.datasource.url=jdbc:h2:mem:photos_test;DB_CLOSE_DELAY=-1",
 "photos.tokens=alice:alice-test-token-00000000000000000,bob:bob-test-token-000000000000000000"
})
class PhotosApplicationTests {
 @LocalServerPort int port;
 static final String A="alice-test-token-00000000000000000",B="bob-test-token-000000000000000000";
 final HttpClient client=HttpClient.newHttpClient();
 HttpResponse<String> send(String method,String path,String token,byte[] body) throws Exception {
  var r=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path));
  if(token!=null)r.header("X-Nightstar-Token",token);
  if(body!=null)r.header("Content-Type","multipart/form-data; boundary=TestBoundary");
  return client.send(r.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofByteArray(body)).build(),HttpResponse.BodyHandlers.ofString());
 }
 byte[] multipart(byte[] image)throws Exception{
  var data=new ByteArrayOutputStream();
  data.write(("--TestBoundary\r\nContent-Disposition: form-data; name=\"data\"; filename=\"test.png\"\r\nContent-Type: image/png\r\n\r\n").getBytes(StandardCharsets.UTF_8));
  data.write(image);data.write("\r\n--TestBoundary--\r\n".getBytes(StandardCharsets.UTF_8));return data.toByteArray();
 }
 @Test void uploadOwnershipAndDeletion()throws Exception{
  assertEquals(401,send("GET","/photos",null,null).statusCode());
  assertEquals(415,send("POST","/photos",A,multipart(new byte[]{1,2,3})).statusCode());
  var image=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(2,2,BufferedImage.TYPE_INT_RGB),"png",image);
  var saved=send("POST","/photos",A,multipart(image.toByteArray()));
  assertEquals(200,saved.statusCode(),saved.body());
  var matcher=Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(saved.body());assertTrue(matcher.find());String id=matcher.group(1);
  try{
   assertEquals(200,send("GET","/photos/"+id,A,null).statusCode());
   assertEquals(404,send("GET","/photos/"+id,B,null).statusCode());
   assertEquals(404,send("GET","/download/"+id,B,null).statusCode());
   assertEquals(404,send("DELETE","/photos/"+id,B,null).statusCode());
   assertEquals(200,send("GET","/download/"+id,A,null).statusCode());
   assertFalse(send("GET","/photos",B,null).body().contains("test.png"));
  }finally{assertEquals(200,send("DELETE","/photos/"+id,A,null).statusCode());}
  assertEquals(404,send("GET","/photos/"+id,A,null).statusCode());
 }
}
