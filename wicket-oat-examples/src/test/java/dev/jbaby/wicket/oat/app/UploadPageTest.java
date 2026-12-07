package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.file.File;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/** The upload demo: a plain file input and a drag-and-drop zone; files up to 5 MB are received. */
@SpringBootTest
class UploadPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheUploadDemo_whenOpened_thenItHasAFileInputAndADropzoneForSeveralFiles() {
        // given: the page

        // when
        tester.startPage(UploadPage.class);

        // then
        TagTester plain = tester.getTagByWicketId("plainUpload").getChild("wicket:id", "input");
        TagTester dropzone = tester.getTagByWicketId("dropzoneUpload").getChild("wicket:id", "input");
        assertThat(plain.getAttribute("type")).isEqualTo("file");
        assertThat(dropzone.getAttribute("type")).isEqualTo("file");
        assertThat(dropzone.getAttribute("multiple")).isEqualTo("multiple");
    }

    @Test
    void givenAOneKilobyteFileChosen_whenUploaded_thenThePageSaysItReceivedIt(@TempDir Path dir) throws IOException {
        // given
        tester.startPage(UploadPage.class);
        choose(Files.write(dir.resolve("notes.txt"), new byte[1024]), "text/plain");

        // when
        tester.executeAjaxEvent("form:upload", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Received notes.txt");
    }

    @Test
    void givenASixMegabyteFileChosen_whenUploaded_thenItIsRejectedAsOverTheLimit(@TempDir Path dir) throws IOException {
        // given
        tester.startPage(UploadPage.class);
        choose(Files.write(dir.resolve("big.bin"), new byte[6 * 1024 * 1024]), "application/octet-stream");

        // when
        tester.executeAjaxEvent("form:upload", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("File must be less than 5MB.").doesNotContain("Received big.bin");
    }

    private void choose(Path file, String contentType) {
        FormTester form = tester.newFormTester("form");
        form.setFile("plainUpload:input", new File(file.toFile()), contentType);
    }
}
