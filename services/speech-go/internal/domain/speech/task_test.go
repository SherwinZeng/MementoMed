package speech

import "testing"

func TestCalculateContentHashMatchesJavaContract(t *testing.T) {
	task := GenerationTask{
		SpeechText: "  myocardial infarction  ", Provider: "aliyun",
		Model: "cosyvoice-v3-flash", Voice: "longxiaochun_v3", Format: "mp3", SampleRate: 24000,
	}
	want := "50b7d5dce3fc052176f40538f028b3292a6ba3bb17d8d6255bd42352b26930dc"
	if got := task.CalculateContentHash(); got != want {
		t.Fatalf("CalculateContentHash() = %s, want %s", got, want)
	}
}

func TestValidateRejectsNonAlibabaProviderBeforePaidSynthesis(t *testing.T) {
	task := testGenerationTask()
	task.Provider = "another-provider"
	if err := task.Validate(); err == nil {
		t.Fatal("Validate() error = nil, want Alibaba-only provider rejection")
	}
}

func testGenerationTask() GenerationTask {
	task := GenerationTask{
		TaskID: "task-1", ReleaseVersion: "2026.08.18", TermID: 6088,
		SpeechText: "myocardial infarction", Provider: "aliyun", Model: "cosyvoice-v3-flash",
		Voice: "longyingmu_v3", Format: "mp3", SampleRate: 24000,
	}
	task.ContentHash = task.CalculateContentHash()
	task.ObjectKey = task.ExpectedObjectKey()
	return task
}
